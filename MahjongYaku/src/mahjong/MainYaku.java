package mahjong;

import mahjong.analyzer.HandAnalyzer;
import mahjong.analyzer.HandDecomposition;
import mahjong.model.*;
import mahjong.yaku.YakuDetector;
import mahjong.yaku.YakuResult;

import java.util.Arrays;
import java.util.List;

/**
 * 麻雀役判定のデモプログラム（旧 Main.java）
 *
 * 各テストケースで手牌・和了条件を設定し、成立役を表示する。
 */
public class MainYaku {

    public static void main(String[] args) throws Exception {
        System.out.println("=== 麻雀役判定システム ===\n");

        testCase01_riichi_tanyao_pinfu();
        testCase02_chiitoi();
        testCase03_toitoi_yakuhai();
        testCase04_honitsu();
        testCase05_chinitsu();
        testCase06_sanshoku_doujun();
        testCase07_ittsu();
        testCase08_iipeiko();
        testCase09_chanta();
        testCase10_daisangen();
        testCase11_kokushi();
        testCase12_suuankou();
        testCase13_chuuren_poutou();
        testCase14_ryuuiisou();
        testCase15_menzen_tsumo();
    }

    // -------------------------------------------------------
    //  テストケース
    // -------------------------------------------------------

    /** 立直・断么九・平和 */
    private static void testCase01_riichi_tanyao_pinfu() {
        // 2m3m4m 2p3p4p 3p4p__ 6s7s8s 6p6p | 和了: 5p (両面待ち 4p-5p-6p)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.pin(2), Tile.pin(3), Tile.pin(4),
                Tile.pin(3), Tile.pin(4),               // 5pを待ち牌として除く
                Tile.sou(6), Tile.sou(7), Tile.sou(8),
                Tile.pin(6), Tile.pin(6)                // 雀頭
        );
        Tile win = Tile.pin(5);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(false).riichi(true).ippatsu(false)
                .roundWind(1).seatWind(1).build();
        judge("立直・タンヤオ・平和", hand);
    }

    /** 七対子 */
    private static void testCase02_chiitoi() {
        List<Tile> closed = Arrays.asList(
                Tile.man(1), Tile.man(1),
                Tile.man(3), Tile.man(3),
                Tile.pin(5), Tile.pin(5),
                Tile.sou(7), Tile.sou(7),
                Tile.sou(2), Tile.sou(2),
                Tile.honor(5), Tile.honor(5), // 白白
                Tile.honor(7)                 // 中 (雀頭候補 + 和了牌)
        );
        Tile win = Tile.honor(7); // 中
        List<Tile> full = addWin(closed, win);
        Hand hand = new Hand.Builder(full, win)
                .tsumo(true).riichi(true)
                .roundWind(1).seatWind(2).build();
        judge("七対子・立直・ツモ", hand);
    }

    /** 対々和・役牌(白・中) */
    private static void testCase03_toitoi_yakuhai() {
        // 111m 333p 白白白 中中中 + 発発(雀頭)
        List<Tile> closed = Arrays.asList(
                Tile.man(1), Tile.man(1), Tile.man(1),
                Tile.pin(3), Tile.pin(3), Tile.pin(3),
                Tile.honor(5), Tile.honor(5), Tile.honor(5), // 白
                Tile.honor(7), Tile.honor(7), Tile.honor(7), // 中
                Tile.honor(6), Tile.honor(6)                 // 発(雀頭)
        );
        Tile win = Tile.man(1);
        List<Tile> full = addWin(closed, win);
        // closedに win が重複するので調整：closed は13枚 + win で14枚
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1), Tile.man(1),
                Tile.pin(3), Tile.pin(3), Tile.pin(3),
                Tile.honor(5), Tile.honor(5), Tile.honor(5),
                Tile.honor(7), Tile.honor(7), Tile.honor(7),
                Tile.honor(6), Tile.honor(6)
        );
        full = addWin(closed13, win);
        Hand hand = new Hand.Builder(full, win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("対々和・役牌(白・中)", hand);
    }

    /** 混一色 */
    private static void testCase04_honitsu() {
        // 1m2m3m 4m5m6m 東東東 中中 + 7m8m9m (副露で3面子)
        Meld open1 = new Meld(MeldType.SHUNTSU,
                Arrays.asList(Tile.man(7), Tile.man(8), Tile.man(9)), true);
        Tile win = Tile.man(6);
        List<Tile> closed10 = Arrays.asList(
                Tile.man(1), Tile.man(2), Tile.man(3),
                Tile.honor(1), Tile.honor(1), Tile.honor(1),
                Tile.honor(7), Tile.honor(7),
                Tile.man(4), Tile.man(5)
        );
        full(closed10, win);
        Hand hand = new Hand.Builder(addWin(closed10, win), win)
                .openMeld(open1)
                .tsumo(false).roundWind(1).seatWind(1).build();
        judge("混一色(副露)", hand);
    }

    /** 清一色 */
    private static void testCase05_chinitsu() {
        // 1p2p3p 4p5p6p 7p8p9p 3p4p5p + 2p2p(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.pin(1), Tile.pin(2), Tile.pin(3),
                Tile.pin(4), Tile.pin(5), Tile.pin(6),
                Tile.pin(7), Tile.pin(8), Tile.pin(9),
                Tile.pin(3), Tile.pin(4), Tile.pin(5),
                Tile.pin(2)
        );
        Tile win = Tile.pin(2);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("清一色", hand);
    }

    /** 三色同順 */
    private static void testCase06_sanshoku_doujun() {
        // 1m2m3m 1p2p3p 1s2s3s 5p5p + 6p6p7p8p9p
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1), Tile.man(2), Tile.man(3),
                Tile.pin(1), Tile.pin(2), Tile.pin(3),
                Tile.sou(1), Tile.sou(2), Tile.sou(3),
                Tile.pin(6), Tile.pin(7), Tile.pin(8),
                Tile.pin(5)
        );
        Tile win = Tile.pin(5);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("三色同順", hand);
    }

    /** 一気通貫 */
    private static void testCase07_ittsu() {
        // 1s2s3s 4s5s6s 7s8s9s + 2m3m4m + 白白(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.sou(1), Tile.sou(2), Tile.sou(3),
                Tile.sou(4), Tile.sou(5), Tile.sou(6),
                Tile.sou(7), Tile.sou(8), Tile.sou(9),
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.honor(5)
        );
        Tile win = Tile.honor(5);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("一気通貫", hand);
    }

    /** 一盃口 */
    private static void testCase08_iipeiko() {
        // 2m3m4m 2m3m4m 6p7p8p + 9s9s(雀頭) + 3p4p5p
        List<Tile> closed13 = Arrays.asList(
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.pin(6), Tile.pin(7), Tile.pin(8),
                Tile.pin(3), Tile.pin(4), Tile.pin(5),
                Tile.sou(9)
        );
        Tile win = Tile.sou(9);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("一盃口", hand);
    }

    /** 混全帯么九 */
    private static void testCase09_chanta() {
        // 1m2m3m 7p8p9p 東東東 + 9s9s9s + 1s1s(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1), Tile.man(2), Tile.man(3),
                Tile.pin(7), Tile.pin(8), Tile.pin(9),
                Tile.honor(1), Tile.honor(1), Tile.honor(1), // 東東東
                Tile.sou(9), Tile.sou(9), Tile.sou(9),
                Tile.sou(1)
        );
        Tile win = Tile.sou(1);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(false).roundWind(1).seatWind(2).build();
        judge("混全帯么九", hand);
    }

    /** 大三元 */
    private static void testCase10_daisangen() {
        // 白白白 発発発 中中中 + 1m2m3m + 9p9p(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.honor(5), Tile.honor(5), Tile.honor(5), // 白
                Tile.honor(6), Tile.honor(6), Tile.honor(6), // 発
                Tile.honor(7), Tile.honor(7), Tile.honor(7), // 中
                Tile.man(1),   Tile.man(2),   Tile.man(3),
                Tile.pin(9)
        );
        Tile win = Tile.pin(9);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("大三元(役満)", hand);
    }

    /** 国士無双 */
    private static void testCase11_kokushi() {
        // 1m9m1p9p1s9s東南西北白発中 + 東(和了)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1),   Tile.man(9),
                Tile.pin(1),   Tile.pin(9),
                Tile.sou(1),   Tile.sou(9),
                Tile.honor(1), Tile.honor(2), Tile.honor(3), Tile.honor(4),
                Tile.honor(5), Tile.honor(6), Tile.honor(7)
        );
        Tile win = Tile.honor(1); // 東
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("国士無双(役満)", hand);
    }

    /** 四暗刻 */
    private static void testCase12_suuankou() {
        // 1m1m1m 3p3p3p 7s7s7s 東東東 + 白白(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1),   Tile.man(1),   Tile.man(1),
                Tile.pin(3),   Tile.pin(3),   Tile.pin(3),
                Tile.sou(7),   Tile.sou(7),   Tile.sou(7),
                Tile.honor(1), Tile.honor(1), Tile.honor(1),
                Tile.honor(5)
        );
        Tile win = Tile.honor(5); // 白
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("四暗刻(役満)", hand);
    }

    /** 九蓮宝燈 */
    private static void testCase13_chuuren_poutou() {
        // 1m1m1m 2m3m4m5m6m7m8m 9m9m9m + 5m(和了)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(1), Tile.man(1), Tile.man(1),
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.man(5), Tile.man(6), Tile.man(7),
                Tile.man(8), Tile.man(9), Tile.man(9), Tile.man(9)
        );
        Tile win = Tile.man(5);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("九蓮宝燈(役満)", hand);
    }

    /** 緑一色 */
    private static void testCase14_ryuuiisou() {
        // 2s3s4s 2s3s4s 6s6s6s 発発発 + 8s8s(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.sou(2), Tile.sou(3), Tile.sou(4),
                Tile.sou(2), Tile.sou(3), Tile.sou(4),
                Tile.sou(6), Tile.sou(6), Tile.sou(6),
                Tile.honor(6), Tile.honor(6), Tile.honor(6), // 発
                Tile.sou(8)
        );
        Tile win = Tile.sou(8);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("緑一色(役満)", hand);
    }

    /** 門前清自摸和 */
    private static void testCase15_menzen_tsumo() {
        // 2m3m4m 5p6p7p 3s4s5s 8s8s8s + 9m9m(雀頭)
        List<Tile> closed13 = Arrays.asList(
                Tile.man(2), Tile.man(3), Tile.man(4),
                Tile.pin(5), Tile.pin(6), Tile.pin(7),
                Tile.sou(3), Tile.sou(4), Tile.sou(5),
                Tile.sou(8), Tile.sou(8), Tile.sou(8),
                Tile.man(9)
        );
        Tile win = Tile.man(9);
        Hand hand = new Hand.Builder(addWin(closed13, win), win)
                .tsumo(true).roundWind(1).seatWind(1).build();
        judge("門前清自摸和", hand);
    }

    // -------------------------------------------------------
    //  ヘルパー
    // -------------------------------------------------------

    private static List<Tile> addWin(List<Tile> tiles, Tile win) {
        java.util.List<Tile> list = new java.util.ArrayList<>(tiles);
        list.add(win);
        return list;
    }

    // IDE 警告抑制用（未使用メソッドのダミー）
    private static void full(List<Tile> t, Tile w) {}

    private static void judge(String label, Hand hand) {
        System.out.println("【" + label + "】");
        System.out.println("  " + hand);

        List<HandDecomposition> decomps = HandAnalyzer.analyze(hand);

        if (decomps.isEmpty()) {
            System.out.println("  → 上がりではありません（役なし）");
            System.out.println();
            return;
        }

        List<YakuResult> results = YakuDetector.detectBest(hand, decomps);

        if (results.isEmpty()) {
            System.out.println("  → 役なし（チョンボ）");
        } else {
            int total = results.stream().mapToInt(YakuResult::getHan).sum();
            System.out.println("  成立役:");
            results.forEach(r -> System.out.println("    ・" + r));
            if (results.stream().anyMatch(r -> r.getYaku().isYakuman())) {
                System.out.println("  合計: 役満");
            } else {
                System.out.println("  合計: " + total + "翻");
            }
        }
        System.out.println();
    }
}
