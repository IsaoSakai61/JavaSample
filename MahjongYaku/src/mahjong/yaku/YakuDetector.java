package mahjong.yaku;

import mahjong.analyzer.HandAnalyzer;
import mahjong.analyzer.HandDecomposition;
import mahjong.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 手牌と分解結果から成立している役を判定する。
 *
 * 使い方:
 *   List<HandDecomposition> decomps = HandAnalyzer.analyze(hand);
 *   List<YakuResult> best = YakuDetector.detectBest(hand, decomps);
 */
public class YakuDetector {

    /**
     * 全分解から最も翻数が高い組み合わせを返す。
     * 役なし(チョンボ)の場合は空リストを返す。
     */
    public static List<YakuResult> detectBest(Hand hand, List<HandDecomposition> decomps) {
        List<YakuResult> best = Collections.emptyList();
        int bestHan = -1;

        for (HandDecomposition d : decomps) {
            List<YakuResult> results = detect(hand, d);
            int total = results.stream().mapToInt(YakuResult::getHan).sum();
            if (total > bestHan) {
                bestHan = total;
                best    = results;
            }
        }
        return best;
    }

    /**
     * 指定された分解に対して成立している役を返す。
     */
    public static List<YakuResult> detect(Hand hand, HandDecomposition decomp) {
        List<YakuResult> results = new ArrayList<>();
        boolean menzen = hand.isMenzen();

        // --- 国士無双 ---
        if (decomp.isKokushi()) {
            results.add(new YakuResult(Yaku.KOKUSHI, 13));
            return results;
        }

        // --- 役満チェック（役満成立時は他の役は付かない） ---
        checkYakuman(hand, decomp, results);
        if (!results.isEmpty()) return results;

        // --- 七対子 ---
        if (decomp.isChiitoi()) {
            results.add(new YakuResult(Yaku.CHIITOI, 2));
            checkRiichi(hand, results);
            checkTanyao(hand, decomp, results);
            return results;
        }

        // --- 通常役 ---
        checkRiichi(hand, results);
        checkMenzenTsumo(hand, results);
        checkTanyao(hand, decomp, results);
        checkPinfu(hand, decomp, results);
        checkIipeiko(hand, decomp, results);
        checkYakuhai(hand, decomp, results);
        checkSanshokuDoujun(hand, decomp, results);
        checkIttsu(hand, decomp, results);
        checkToitoi(hand, decomp, results);
        checkSanankou(hand, decomp, results);
        checkChanta(hand, decomp, results);
        checkSanshokuDoukou(hand, decomp, results);
        checkHonitsu(hand, decomp, results);
        checkJunchan(hand, decomp, results);
        checkRyanpeiko(hand, decomp, results);
        checkChinitsu(hand, decomp, results);

        return results;
    }

    // =========================================================
    //  役満
    // =========================================================

    private static void checkYakuman(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        checkSuuankou(hand, decomp, out);
        checkDaisangen(hand, decomp, out);
        checkShousuushii(hand, decomp, out);
        checkDaisuushii(hand, decomp, out);
        checkTsuuiisou(hand, decomp, out);
        checkChinroutou(hand, decomp, out);
        checkRyuuiisou(hand, decomp, out);
        checkChuurenPoutou(hand, decomp, out);
        checkSuukantsu(hand, decomp, out);

        // 天和 (親の第一ツモ) / 地和 (子の第一ツモ)
        // ※ゲームロジックから注入された場合のみ判定
    }

    /** 四暗刻 */
    private static void checkSuuankou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        if (!hand.isMenzen()) return;
        List<Meld> mentsu = decomp.getMentsu();
        long closedKoutsu = mentsu.stream()
                .filter(m -> (m.isKoutsu() || m.isKantsu()) && !m.isOpen())
                .count();
        if (closedKoutsu == 4) {
            out.add(new YakuResult(Yaku.SUUANKOU, 13));
        }
    }

    /** 大三元 */
    private static void checkDaisangen(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        List<Meld> mentsu = decomp.getMentsu();
        boolean haku  = mentsu.stream().anyMatch(m -> (m.isKoutsu() || m.isKantsu())
                && m.getBaseTile().equals(Tile.honor(5)));
        boolean hatsu = mentsu.stream().anyMatch(m -> (m.isKoutsu() || m.isKantsu())
                && m.getBaseTile().equals(Tile.honor(6)));
        boolean chun  = mentsu.stream().anyMatch(m -> (m.isKoutsu() || m.isKantsu())
                && m.getBaseTile().equals(Tile.honor(7)));
        if (haku && hatsu && chun) {
            out.add(new YakuResult(Yaku.DAISANGEN, 13));
        }
    }

    /** 小四喜 */
    private static void checkShousuushii(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        // 既に大四喜として検出されていれば不要
        List<Meld> mentsu = decomp.getMentsu();
        Meld jantai = decomp.getJantai();

        long windKoutsu = mentsu.stream()
                .filter(m -> (m.isKoutsu() || m.isKantsu()) && m.getBaseTile().isWind())
                .count();
        boolean windPair = jantai != null && jantai.getBaseTile().isWind();

        if (windKoutsu == 3 && windPair) {
            out.add(new YakuResult(Yaku.SHOUSUUSHII, 13));
        }
    }

    /** 大四喜 */
    private static void checkDaisuushii(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        List<Meld> mentsu = decomp.getMentsu();
        long windKoutsu = mentsu.stream()
                .filter(m -> (m.isKoutsu() || m.isKantsu()) && m.getBaseTile().isWind())
                .count();
        if (windKoutsu == 4) {
            out.add(new YakuResult(Yaku.DAISUUSHII, 26));
        }
    }

    /** 字一色 */
    private static void checkTsuuiisou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean all = hand.getClosedTiles().stream().allMatch(Tile::isHonor)
                && hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream()).allMatch(Tile::isHonor);
        if (all) out.add(new YakuResult(Yaku.TSUUIISOU, 13));
    }

    /** 清老頭 */
    private static void checkChinroutou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean all = hand.getClosedTiles().stream().allMatch(Tile::isTerminal)
                && hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream()).allMatch(Tile::isTerminal);
        if (all) out.add(new YakuResult(Yaku.CHINROUTOU, 13));
    }

    /** 緑一色 */
    private static void checkRyuuiisou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean all = hand.getClosedTiles().stream().allMatch(Tile::isGreen)
                && hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream()).allMatch(Tile::isGreen);
        if (all) out.add(new YakuResult(Yaku.RYUUIISOU, 13));
    }

    /** 九蓮宝燈 */
    private static void checkChuurenPoutou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        if (!hand.isMenzen()) return;
        List<Tile> tiles = hand.getClosedTiles();
        if (tiles.size() != 14) return;

        // 全牌が同スート
        TileType suit = tiles.get(0).getType();
        if (!suit.isNumberTile()) return;
        if (!tiles.stream().allMatch(t -> t.getType() == suit)) return;

        // 1,1,1,2,3,4,5,6,7,8,9,9,9 + 1枚 の構成
        int[] counts = HandAnalyzer.tilesToCounts(tiles);
        int base = (suit == TileType.MAN) ? 0 : (suit == TileType.PIN) ? 9 : 18;
        int[] required = {3, 1, 1, 1, 1, 1, 1, 1, 3}; // 1m×3, 2-8m×1, 9m×3
        for (int i = 0; i < 9; i++) {
            if (counts[base + i] < required[i]) return;
        }
        out.add(new YakuResult(Yaku.CHUUREN_POUTOU, 13));
    }

    /** 四槓子 */
    private static void checkSuukantsu(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        long kantsu = decomp.getMentsu().stream().filter(Meld::isKantsu).count()
                + hand.getOpenMelds().stream().filter(Meld::isKantsu).count();
        if (kantsu == 4) out.add(new YakuResult(Yaku.SUUKANTSU, 13));
    }

    // =========================================================
    //  通常役
    // =========================================================

    /** 立直 / 一発 */
    private static void checkRiichi(Hand hand, List<YakuResult> out) {
        if (hand.isRiichi()) {
            out.add(new YakuResult(Yaku.RIICHI, 1));
            if (hand.isIppatsu()) out.add(new YakuResult(Yaku.IPPATSU, 1));
        }
    }

    /** 門前清自摸和 */
    private static void checkMenzenTsumo(Hand hand, List<YakuResult> out) {
        if (hand.isMenzen() && hand.isTsumo()) {
            out.add(new YakuResult(Yaku.MENZEN_TSUMO, 1));
        }
    }

    /** 断么九 — 全牌が2-8の数牌 */
    private static void checkTanyao(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean allSimples = hand.getClosedTiles().stream().noneMatch(Tile::isTerminalOrHonor)
                && hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream())
                        .noneMatch(Tile::isTerminalOrHonor);
        if (allSimples) {
            out.add(new YakuResult(Yaku.TANYAO, Yaku.TANYAO.getHan(!hand.isMenzen())));
        }
    }

    /**
     * 平和 — 全面子が順子、雀頭が役牌以外、両面待ち
     */
    private static void checkPinfu(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        if (!hand.isMenzen()) return;

        List<Meld> mentsu = decomp.getMentsu();
        if (mentsu.stream().anyMatch(m -> !m.isShuntsu())) return; // 全順子

        Meld jantai = decomp.getJantai();
        if (jantai == null) return;
        Tile pair = jantai.getBaseTile();

        // 雀頭が役牌でないこと
        if (pair.isDragon()) return;
        if (pair.isWind() && pair.getNumber() == hand.getRoundWind()) return;
        if (pair.isWind() && pair.getNumber() == hand.getSeatWind()) return;

        // 両面待ちかチェック
        if (isRyannmen(hand.getWinTile(), mentsu)) {
            out.add(new YakuResult(Yaku.PINFU, 1));
        }
    }

    /** 和了牌が順子の両端で、且つその端が老頭牌でないか判定 */
    private static boolean isRyannmen(Tile winTile, List<Meld> mentsu) {
        for (Meld m : mentsu) {
            if (!m.isShuntsu()) continue;
            List<Tile> t = m.getTiles();
            Tile lo = t.get(0);
            Tile hi = t.get(2);

            // 和了牌が最低牌 → 高端待ち（和了牌=lo の場合は低端で待ち成功、hi 側も有効）
            if (winTile.equals(lo) && lo.getNumber() != 1) return true;
            // 和了牌が最高牌 → 低端待ち
            if (winTile.equals(hi) && hi.getNumber() != 9) return true;
        }
        return false;
    }

    /** 一盃口 — 同じ順子が2つ（門前のみ） */
    private static void checkIipeiko(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        if (!hand.isMenzen()) return;
        List<Meld> shuntsu = decomp.getMentsu().stream()
                .filter(Meld::isShuntsu).collect(Collectors.toList());
        if (shuntsu.size() < 2) return;

        for (int i = 0; i < shuntsu.size(); i++) {
            for (int j = i + 1; j < shuntsu.size(); j++) {
                if (sameMeld(shuntsu.get(i), shuntsu.get(j))) {
                    out.add(new YakuResult(Yaku.IIPEIKO, 1));
                    return;
                }
            }
        }
    }

    /** 二盃口 — 一盃口が2組（門前のみ） */
    private static void checkRyanpeiko(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        if (!hand.isMenzen()) return;
        // 既に一盃口が検出されていた場合はスキップ
        List<Meld> shuntsu = decomp.getMentsu().stream()
                .filter(Meld::isShuntsu).collect(Collectors.toList());
        if (shuntsu.size() < 4) return;

        // 4順子を2組の一盃口に分けられるか
        boolean[][] used = new boolean[4][4];
        int pairs = 0;
        List<Meld> remaining = new ArrayList<>(shuntsu);
        for (int i = 0; i < remaining.size(); i++) {
            if (used[i][i]) continue;
            for (int j = i + 1; j < remaining.size(); j++) {
                if (!used[j][j] && sameMeld(remaining.get(i), remaining.get(j))) {
                    used[i][i] = true;
                    used[j][j] = true;
                    pairs++;
                    break;
                }
            }
        }
        if (pairs >= 2) {
            // 二盃口なら一盃口は除去して二盃口で3翻
            out.removeIf(r -> r.getYaku() == Yaku.IIPEIKO);
            out.add(new YakuResult(Yaku.RYANPEIKO, 3));
        }
    }

    private static boolean sameMeld(Meld a, Meld b) {
        return a.getBaseTile().equals(b.getBaseTile())
                && a.getType() == b.getType();
    }

    /** 役牌 */
    private static void checkYakuhai(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean open = !hand.isMenzen();
        for (Meld m : decomp.getMentsu()) {
            if (!m.isKoutsu() && !m.isKantsu()) continue;
            Tile base = m.getBaseTile();
            if (!base.isHonor()) continue;

            int n = base.getNumber();
            if (n == 5) out.add(new YakuResult(Yaku.YAKUHAI_HAKU,  Yaku.YAKUHAI_HAKU.getHan(open)));
            if (n == 6) out.add(new YakuResult(Yaku.YAKUHAI_HATSU, Yaku.YAKUHAI_HATSU.getHan(open)));
            if (n == 7) out.add(new YakuResult(Yaku.YAKUHAI_CHUN,  Yaku.YAKUHAI_CHUN.getHan(open)));
            if (base.isWind() && n == hand.getRoundWind())
                out.add(new YakuResult(Yaku.YAKUHAI_ROUND, Yaku.YAKUHAI_ROUND.getHan(open)));
            if (base.isWind() && n == hand.getSeatWind())
                out.add(new YakuResult(Yaku.YAKUHAI_SEAT,  Yaku.YAKUHAI_SEAT.getHan(open)));
        }
    }

    /** 三色同順 — 3スートで同じ数字の順子 */
    private static void checkSanshokuDoujun(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        List<Meld> shuntsu = decomp.getMentsu().stream()
                .filter(Meld::isShuntsu).collect(Collectors.toList());

        Set<Integer> manStart = new HashSet<>(), pinStart = new HashSet<>(), souStart = new HashSet<>();
        for (Meld m : shuntsu) {
            Tile base = m.getBaseTile();
            int n = base.getNumber();
            switch (base.getType()) {
                case MAN: manStart.add(n); break;
                case PIN: pinStart.add(n); break;
                case SOU: souStart.add(n); break;
                default: break;
            }
        }
        for (int n : manStart) {
            if (pinStart.contains(n) && souStart.contains(n)) {
                boolean open = !hand.isMenzen();
                out.add(new YakuResult(Yaku.SANSHOKU_DOUJUN, Yaku.SANSHOKU_DOUJUN.getHan(open)));
                return;
            }
        }
    }

    /** 一気通貫 — 同スートで 123・456・789 */
    private static void checkIttsu(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        List<Meld> shuntsu = decomp.getMentsu().stream()
                .filter(Meld::isShuntsu).collect(Collectors.toList());

        for (TileType suit : new TileType[]{TileType.MAN, TileType.PIN, TileType.SOU}) {
            boolean has123 = false, has456 = false, has789 = false;
            for (Meld m : shuntsu) {
                Tile b = m.getBaseTile();
                if (b.getType() != suit) continue;
                int n = b.getNumber();
                if (n == 1) has123 = true;
                if (n == 4) has456 = true;
                if (n == 7) has789 = true;
            }
            if (has123 && has456 && has789) {
                boolean open = !hand.isMenzen();
                out.add(new YakuResult(Yaku.ITTSU, Yaku.ITTSU.getHan(open)));
                return;
            }
        }
    }

    /** 対々和 — 全面子が刻子 */
    private static void checkToitoi(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        boolean all = decomp.getMentsu().stream()
                .allMatch(m -> m.isKoutsu() || m.isKantsu());
        if (all && !decomp.getMentsu().isEmpty()) {
            out.add(new YakuResult(Yaku.TOITOI, 2));
        }
    }

    /** 三暗刻 — 鳴きでない刻子が3つ */
    private static void checkSanankou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        long closed = decomp.getMentsu().stream()
                .filter(m -> (m.isKoutsu() || m.isKantsu()) && !m.isOpen())
                .count();
        if (closed >= 3) out.add(new YakuResult(Yaku.SANANKOU, 2));
    }

    /** 混全帯么九 — 全面子・雀頭に老頭牌or字牌が含まれる（清一色・字一色でない） */
    private static void checkChanta(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        Meld jantai = decomp.getJantai();
        if (jantai == null) return;
        if (!jantai.containsTerminalOrHonor()) return;

        boolean allContain = decomp.getMentsu().stream()
                .allMatch(Meld::containsTerminalOrHonor);
        if (!allContain) return;

        // 字牌を含むこと（純全帯との区別は後で）
        boolean hasHonor = hand.getClosedTiles().stream().anyMatch(Tile::isHonor)
                || hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream()).anyMatch(Tile::isHonor);
        if (!hasHonor) return; // 純全帯么九 側で処理

        boolean open = !hand.isMenzen();
        out.add(new YakuResult(Yaku.CHANTA, Yaku.CHANTA.getHan(open)));
    }

    /** 三色同刻 — 3スートで同じ数字の刻子 */
    private static void checkSanshokuDoukou(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        List<Meld> koutsu = decomp.getMentsu().stream()
                .filter(m -> m.isKoutsu() || m.isKantsu())
                .collect(Collectors.toList());

        Set<Integer> man = new HashSet<>(), pin = new HashSet<>(), sou = new HashSet<>();
        for (Meld m : koutsu) {
            Tile b = m.getBaseTile();
            if (!b.getType().isNumberTile()) continue;
            switch (b.getType()) {
                case MAN: man.add(b.getNumber()); break;
                case PIN: pin.add(b.getNumber()); break;
                case SOU: sou.add(b.getNumber()); break;
                default: break;
            }
        }
        for (int n : man) {
            if (pin.contains(n) && sou.contains(n)) {
                out.add(new YakuResult(Yaku.SANSHOKU_DOUKOU, 2));
                return;
            }
        }
    }

    /** 混一色 — 1スートの数牌＋字牌 */
    private static void checkHonitsu(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        Set<TileType> suitTypes = getAllSuits(hand);
        if (suitTypes.size() == 1 && !suitTypes.contains(TileType.HONOR)) return; // 清一色で処理
        if (suitTypes.size() == 2 && suitTypes.contains(TileType.HONOR)) {
            boolean open = !hand.isMenzen();
            out.add(new YakuResult(Yaku.HONITSU, Yaku.HONITSU.getHan(open)));
        }
    }

    /** 純全帯么九 — 全面子・雀頭に老頭牌が含まれる（字牌なし） */
    private static void checkJunchan(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        Meld jantai = decomp.getJantai();
        if (jantai == null) return;
        if (!jantai.containsTerminalOrHonor()) return;
        if (jantai.getBaseTile().isHonor()) return; // 字牌頭は純全帯不可

        boolean allContain = decomp.getMentsu().stream().allMatch(m -> {
            if (m.isKoutsu() || m.isKantsu()) return m.getBaseTile().isTerminal();
            // 順子: 1,2,3 or 7,8,9 のみ
            Tile base = m.getBaseTile();
            return base.getNumber() == 1 || base.getNumber() == 7;
        });
        if (!allContain) return;

        // 字牌を含まないこと
        boolean hasHonor = hand.getClosedTiles().stream().anyMatch(Tile::isHonor)
                || hand.getOpenMelds().stream()
                        .flatMap(m -> m.getTiles().stream()).anyMatch(Tile::isHonor);
        if (hasHonor) return;

        // 混全帯との重複を除去（純全帯が上位）
        out.removeIf(r -> r.getYaku() == Yaku.CHANTA);

        boolean open = !hand.isMenzen();
        out.add(new YakuResult(Yaku.JUNCHAN, Yaku.JUNCHAN.getHan(open)));
    }

    /** 清一色 — 1スートの数牌のみ */
    private static void checkChinitsu(Hand hand, HandDecomposition decomp, List<YakuResult> out) {
        Set<TileType> suits = getAllSuits(hand);
        if (suits.size() == 1 && !suits.contains(TileType.HONOR)) {
            // 混一色が既に付いていれば除去
            out.removeIf(r -> r.getYaku() == Yaku.HONITSU);
            boolean open = !hand.isMenzen();
            out.add(new YakuResult(Yaku.CHINITSU, Yaku.CHINITSU.getHan(open)));
        }
    }

    // =========================================================
    //  ユーティリティ
    // =========================================================

    private static Set<TileType> getAllSuits(Hand hand) {
        Set<TileType> s = new HashSet<>();
        hand.getClosedTiles().forEach(t -> s.add(t.getType()));
        hand.getOpenMelds().stream()
                .flatMap(m -> m.getTiles().stream())
                .forEach(t -> s.add(t.getType()));
        return s;
    }
}
