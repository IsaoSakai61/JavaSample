package mahjong;

import mahjong.analyzer.ShantenCalculator;
import mahjong.model.Tile;

import java.util.Arrays;
import java.util.List;

/**
 * 手牌13枚からシャンテン数と待ち牌を表示するデモプログラム。
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== シャンテン数・待ち牌判定システム ===\n");

        // テンパイ（両面待ち）
        demo("両面待ち（平和形）",
                Arrays.asList(
                        Tile.man(2), Tile.man(3), Tile.man(4),
                        Tile.pin(2), Tile.pin(3), Tile.pin(4),
                        Tile.pin(3), Tile.pin(4),
                        Tile.sou(6), Tile.sou(7), Tile.sou(8),
                        Tile.pin(6), Tile.pin(6)
                ));

        // テンパイ（単騎待ち）
        demo("単騎待ち",
                Arrays.asList(
                        Tile.man(1), Tile.man(2), Tile.man(3),
                        Tile.pin(4), Tile.pin(5), Tile.pin(6),
                        Tile.sou(7), Tile.sou(8), Tile.sou(9),
                        Tile.man(7), Tile.man(8), Tile.man(9),
                        Tile.sou(1)
                ));

        // テンパイ（七対子）
        demo("七対子テンパイ",
                Arrays.asList(
                        Tile.man(1), Tile.man(1),
                        Tile.man(3), Tile.man(3),
                        Tile.pin(5), Tile.pin(5),
                        Tile.sou(7), Tile.sou(7),
                        Tile.sou(2), Tile.sou(2),
                        Tile.honor(5), Tile.honor(5),
                        Tile.honor(7)
                ));

        // テンパイ（国士無双）
        demo("国士無双テンパイ（13面待ち）",
                Arrays.asList(
                        Tile.man(1),   Tile.man(9),
                        Tile.pin(1),   Tile.pin(9),
                        Tile.sou(1),   Tile.sou(9),
                        Tile.honor(1), Tile.honor(2), Tile.honor(3), Tile.honor(4),
                        Tile.honor(5), Tile.honor(6), Tile.honor(7)
                ));

        // テンパイ（嵌張待ち）
        demo("嵌張待ち",
                Arrays.asList(
                        Tile.man(1), Tile.man(2), Tile.man(3),
                        Tile.pin(4), Tile.pin(5), Tile.pin(6),
                        Tile.sou(7), Tile.sou(8), Tile.sou(9),
                        Tile.man(5), Tile.man(7),
                        Tile.sou(3), Tile.sou(3)
                ));

        // テンパイ（シャボ待ち）
        demo("シャボ待ち",
                Arrays.asList(
                        Tile.man(1), Tile.man(2), Tile.man(3),
                        Tile.pin(4), Tile.pin(5), Tile.pin(6),
                        Tile.sou(7), Tile.sou(8), Tile.sou(9),
                        Tile.man(5), Tile.man(5),
                        Tile.sou(3), Tile.sou(3)
                ));

        // 1シャンテン
        demo("1シャンテン",
                Arrays.asList(
                        Tile.man(1), Tile.man(2), Tile.man(3),
                        Tile.pin(4), Tile.pin(5), Tile.pin(6),
                        Tile.sou(7), Tile.sou(8), Tile.sou(9),
                        Tile.man(5), Tile.man(7),
                        Tile.sou(2), Tile.sou(4)
                ));

        // 2シャンテン
        demo("2シャンテン",
                Arrays.asList(
                        Tile.man(1), Tile.man(3),
                        Tile.pin(5), Tile.pin(7),
                        Tile.sou(2), Tile.sou(4),
                        Tile.man(6), Tile.man(8),
                        Tile.pin(1), Tile.pin(3),
                        Tile.sou(6), Tile.sou(8),
                        Tile.honor(1)
                ));
    }

    private static void demo(String label, List<Tile> tiles13) {
        System.out.println("【" + label + "】");
        System.out.println("  手牌: " + toStr(tiles13));

        int shanten = ShantenCalculator.calcShanten(tiles13);

        if (shanten == -1) {
            System.out.println("  シャンテン数: 和了形");
        } else {
            System.out.println("  シャンテン数: " + shanten);
        }

        if (shanten == 0) {
            List<Tile> waits = ShantenCalculator.calcWaitingTiles(tiles13);
            System.out.println("  待ち牌: " + toStr(waits));
        }

        System.out.println();
    }

    private static String toStr(List<Tile> tiles) {
        StringBuilder sb = new StringBuilder();
        for (Tile t : tiles) sb.append(t).append(" ");
        return sb.toString().trim();
    }
}
