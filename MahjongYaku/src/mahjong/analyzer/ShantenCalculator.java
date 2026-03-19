package mahjong.analyzer;

import mahjong.model.Tile;

import java.util.ArrayList;
import java.util.List;

/**
 * シャンテン数と待ち牌を計算するクラス。
 *
 * 牌インデックス: 萬子0-8 / 筒子9-17 / 索子18-26 / 字牌27-33
 */
public class ShantenCalculator {

    // 国士無双で必要な幺九牌・字牌のインデックス
    private static final int[] KOKUSHI_IDX = {0, 8, 9, 17, 18, 26, 27, 28, 29, 30, 31, 32, 33};

    /** 牌 → インデックス変換 */
    private static int idx(Tile t) {
        return t.getType().ordinal() * 9 + (t.getNumber() - 1);
    }

    /** インデックス → 牌変換 */
    private static Tile tileOf(int i) {
        int suit = i / 9;
        int num  = i % 9 + 1;
        switch (suit) {
            case 0: return Tile.man(num);
            case 1: return Tile.pin(num);
            case 2: return Tile.sou(num);
            case 3: return Tile.honor(num);
            default: throw new IllegalArgumentException("Invalid index: " + i);
        }
    }

    /** 13枚（または任意枚数）のシャンテン数を返す。和了形は -1。 */
    public static int calcShanten(List<Tile> tiles) {
        int[] counts = toCounts(tiles);
        return Math.min(regularShanten(counts),
               Math.min(chitoiShanten(counts), kokushiShanten(counts)));
    }

    /**
     * 13枚の手牌から待ち牌一覧を返す。
     * シャンテン数が 0（テンパイ）のときのみ意味を持つ。
     */
    public static List<Tile> calcWaitingTiles(List<Tile> tiles13) {
        int[] counts = toCounts(tiles13);
        List<Tile> waits = new ArrayList<>();
        for (int i = 0; i < 34; i++) {
            if (counts[i] >= 4) continue; // 同種牌は最大4枚
            counts[i]++;
            int s = Math.min(regularShanten(counts),
                    Math.min(chitoiShanten(counts), kokushiShanten(counts)));
            counts[i]--;
            if (s == -1) waits.add(tileOf(i));
        }
        return waits;
    }

    // -------------------------------------------------------
    //  通常手シャンテン数（再帰探索）
    // -------------------------------------------------------

    private static int regularShanten(int[] counts) {
        int[] c = counts.clone();
        int[] best = {Integer.MAX_VALUE};
        searchRegular(c, 0, 0, 0, false, best);
        return best[0];
    }

    /**
     * @param c        牌の枚数配列（変更しながら探索、戻し操作あり）
     * @param pos      現在処理中のインデックス
     * @param mentsu   確定した面子数
     * @param taitsu   確定した搭子（対子含む）数
     * @param hasJantai 雀頭が確定しているか
     * @param best     最小シャンテン数を保持する配列
     */
    private static void searchRegular(int[] c, int pos, int mentsu, int taitsu,
                                      boolean hasJantai, int[] best) {
        // 残り枠内に収まるよう搭子数を制限してシャンテン数を算出
        int cappedTaitsu = Math.min(taitsu, 4 - mentsu);
        int shanten = 8 - 2 * mentsu - cappedTaitsu - (hasJantai ? 1 : 0);
        best[0] = Math.min(best[0], shanten);
        if (best[0] == -1) return; // 既に和了形

        // 次の牌を探す
        while (pos < 34 && c[pos] == 0) pos++;
        if (pos >= 34) return;

        int suit = pos / 9; // 0=萬 1=筒 2=索 3=字
        int rank = pos % 9; // 0-indexed (0=1, 8=9)

        // 刻子（3枚同種）
        if (c[pos] >= 3) {
            c[pos] -= 3;
            searchRegular(c, pos, mentsu + 1, taitsu, hasJantai, best);
            c[pos] += 3;
        }

        // 順子（3枚連続、数牌のみ）
        if (suit < 3 && rank <= 6 && c[pos + 1] > 0 && c[pos + 2] > 0) {
            c[pos]--; c[pos + 1]--; c[pos + 2]--;
            searchRegular(c, pos, mentsu + 1, taitsu, hasJantai, best);
            c[pos]++; c[pos + 1]++; c[pos + 2]++;
        }

        // 雀頭
        if (!hasJantai && c[pos] >= 2) {
            c[pos] -= 2;
            searchRegular(c, pos, mentsu, taitsu, true, best);
            c[pos] += 2;
        }

        // 対子搭子（同種2枚）
        if (c[pos] >= 2) {
            c[pos] -= 2;
            searchRegular(c, pos, mentsu, taitsu + 1, hasJantai, best);
            c[pos] += 2;
        }

        // 両面・辺張搭子（連続2枚）
        if (suit < 3 && rank <= 7 && c[pos + 1] > 0) {
            c[pos]--; c[pos + 1]--;
            searchRegular(c, pos, mentsu, taitsu + 1, hasJantai, best);
            c[pos]++; c[pos + 1]++;
        }

        // 嵌張搭子（1枚飛び）
        if (suit < 3 && rank <= 6 && c[pos + 2] > 0) {
            c[pos]--; c[pos + 2]--;
            searchRegular(c, pos, mentsu, taitsu + 1, hasJantai, best);
            c[pos]++; c[pos + 2]++;
        }

        // 孤立牌としてスキップ
        c[pos]--;
        searchRegular(c, pos, mentsu, taitsu, hasJantai, best);
        c[pos]++;
    }

    // -------------------------------------------------------
    //  七対子シャンテン数
    // -------------------------------------------------------

    private static int chitoiShanten(int[] counts) {
        int pairs = 0;
        for (int c : counts) {
            if (c >= 2) pairs++;
        }
        pairs = Math.min(pairs, 7);
        return 6 - pairs;
    }

    // -------------------------------------------------------
    //  国士無双シャンテン数
    // -------------------------------------------------------

    private static int kokushiShanten(int[] counts) {
        int kinds = 0;
        boolean hasPair = false;
        for (int i : KOKUSHI_IDX) {
            if (counts[i] >= 1) kinds++;
            if (counts[i] >= 2) hasPair = true;
        }
        return 13 - kinds - (hasPair ? 1 : 0);
    }

    // -------------------------------------------------------
    //  ユーティリティ
    // -------------------------------------------------------

    private static int[] toCounts(List<Tile> tiles) {
        int[] counts = new int[34];
        for (Tile t : tiles) counts[idx(t)]++;
        return counts;
    }
}
