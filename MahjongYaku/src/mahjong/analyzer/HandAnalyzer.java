package mahjong.analyzer;

import mahjong.model.*;

import java.util.*;

/**
 * 手牌を面子+雀頭に分解するエンジン。
 * 標準形（4面子1雀頭）・七対子・国士無双 に対応。
 *
 * 牌のインデックス体系:
 *   0- 8 : 1m-9m (萬子)
 *   9-17 : 1p-9p (筒子)
 *  18-26 : 1s-9s (索子)
 *  27-33 : 1z-7z (字牌: 東南西北白発中)
 */
public class HandAnalyzer {

    static final int TOTAL = 34;

    /** 牌 → インデックス */
    public static int tileToIndex(Tile t) {
        switch (t.getType()) {
            case MAN:   return t.getNumber() - 1;
            case PIN:   return 9  + t.getNumber() - 1;
            case SOU:   return 18 + t.getNumber() - 1;
            case HONOR: return 27 + t.getNumber() - 1;
            default: throw new IllegalArgumentException("Unknown type: " + t.getType());
        }
    }

    /** インデックス → 牌 */
    public static Tile indexToTile(int idx) {
        if (idx <  9) return Tile.man(idx + 1);
        if (idx < 18) return Tile.pin(idx - 9  + 1);
        if (idx < 27) return Tile.sou(idx - 18 + 1);
        return Tile.honor(idx - 27 + 1);
    }

    /** インデックスが数牌か */
    static boolean isNumberIndex(int idx) { return idx < 27; }

    /** インデックスが順子の先頭になれるか（同スートで+1,+2が存在する位置） */
    static boolean canStartShuntsu(int idx) {
        if (idx >= 27) return false;      // 字牌は順子不可
        return (idx % 9) <= 6;           // スート内の 1-7 のみ（8,9は開始不可）
    }

    // --- メイン API ---

    /**
     * 手牌の全分解パターンを返す。
     * hand.getClosedTiles() が和了牌込みの14枚(または副露後の枚数)であること。
     */
    public static List<HandDecomposition> analyze(Hand hand) {
        List<HandDecomposition> results = new ArrayList<>();

        List<Tile> closed = hand.getClosedTiles(); // 和了牌込み

        // 門前のみのチェック
        if (hand.isMenzen()) {
            HandDecomposition chiitoi = checkChiitoi(closed);
            if (chiitoi != null) results.add(chiitoi);

            HandDecomposition kokushi = checkKokushi(closed);
            if (kokushi != null) results.add(kokushi);
        }

        // 標準形（4面子1雀頭）の全分解
        int[] counts = tilesToCounts(closed);
        int menzenNeeded = 4 - hand.getOpenMelds().size();

        Set<Integer> triedJantai = new HashSet<>();
        for (int i = 0; i < TOTAL; i++) {
            if (counts[i] >= 2 && !triedJantai.contains(i)) {
                triedJantai.add(i);
                counts[i] -= 2;

                List<List<int[]>> mentsuSets = new ArrayList<>();
                findMentsu(counts, 0, menzenNeeded, new ArrayList<>(), mentsuSets);

                for (List<int[]> ms : mentsuSets) {
                    List<Meld> melds = new ArrayList<>(hand.getOpenMelds());

                    Tile jantaiTile = indexToTile(i);
                    melds.add(new Meld(MeldType.JANTAI,
                            Arrays.asList(jantaiTile, jantaiTile), false));

                    for (int[] m : ms) {
                        List<Tile> mTiles = new ArrayList<>();
                        for (int idx : m) mTiles.add(indexToTile(idx));
                        MeldType mt = (m[0] == m[1]) ? MeldType.KOUTSU : MeldType.SHUNTSU;
                        melds.add(new Meld(mt, mTiles, false));
                    }

                    results.add(new HandDecomposition(melds, false, false));
                }

                counts[i] += 2;
            }
        }

        return results;
    }

    // --- 標準形の再帰分解 ---

    /*
     * counts の牌を exactly needed 個の面子に分解できる全パターンを results に追加。
     * counts は呼び出し元が管理（バックトラック）。
     */
    private static void findMentsu(int[] counts, int pos, int needed,
                                   List<int[]> current, List<List<int[]>> results) {
        // 最初の非ゼロ位置まで進む
        while (pos < TOTAL && counts[pos] == 0) pos++;

        if (pos >= TOTAL) {
            if (needed == 0) results.add(new ArrayList<>(current));
            return;
        }
        if (needed == 0) return; // 牌が残っているのに面子が不要 → 失敗

        // 刻子を試みる
        if (counts[pos] >= 3) {
            counts[pos] -= 3;
            current.add(new int[]{pos, pos, pos});
            findMentsu(counts, pos, needed - 1, current, results);
            current.remove(current.size() - 1);
            counts[pos] += 3;
        }

        // 順子を試みる
        if (canStartShuntsu(pos) && counts[pos + 1] > 0 && counts[pos + 2] > 0) {
            counts[pos]--;
            counts[pos + 1]--;
            counts[pos + 2]--;
            current.add(new int[]{pos, pos + 1, pos + 2});
            findMentsu(counts, pos, needed - 1, current, results);
            current.remove(current.size() - 1);
            counts[pos]++;
            counts[pos + 1]++;
            counts[pos + 2]++;
        }
    }

    // --- 七対子チェック ---

    private static HandDecomposition checkChiitoi(List<Tile> tiles) {
        if (tiles.size() != 14) return null;

        int[] counts = tilesToCounts(tiles);
        List<Meld> pairs = new ArrayList<>();

        for (int i = 0; i < TOTAL; i++) {
            if (counts[i] == 0) continue;
            if (counts[i] != 2) return null; // ちょうど2枚でなければ不可
            Tile t = indexToTile(i);
            pairs.add(new Meld(MeldType.JANTAI, Arrays.asList(t, t), false));
        }

        if (pairs.size() != 7) return null;
        return new HandDecomposition(pairs, true, false);
    }

    // --- 国士無双チェック ---

    private static final int[] KOKUSHI_INDICES =
            {0, 8, 9, 17, 18, 26, 27, 28, 29, 30, 31, 32, 33};

    private static HandDecomposition checkKokushi(List<Tile> tiles) {
        if (tiles.size() != 14) return null;

        int[] counts = tilesToCounts(tiles);
        boolean hasDouble = false;

        for (int idx : KOKUSHI_INDICES) {
            if (counts[idx] == 0) return null;
            if (counts[idx] >= 2) hasDouble = true;
        }
        if (!hasDouble) return null;

        // 余分な牌がないか確認
        outer:
        for (int i = 0; i < TOTAL; i++) {
            if (counts[i] == 0) continue;
            for (int r : KOKUSHI_INDICES) {
                if (r == i) continue outer;
            }
            return null; // 不要な牌がある
        }

        // ダミー面子（国士は特殊形として扱う）
        List<Meld> dummy = new ArrayList<>();
        dummy.add(new Meld(MeldType.KOUTSU,
                Arrays.asList(Tile.man(1), Tile.man(9), Tile.pin(1)), false));
        return new HandDecomposition(dummy, false, true);
    }

    // --- ユーティリティ ---

    public static int[] tilesToCounts(List<Tile> tiles) {
        int[] counts = new int[TOTAL];
        for (Tile t : tiles) counts[tileToIndex(t)]++;
        return counts;
    }
}
