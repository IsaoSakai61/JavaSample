package mahjong.model;

/**
 * 麻雀の牌を表すクラス
 * 萬子(MAN)/筒子(PIN)/索子(SOU): number=1-9
 * 字牌(HONOR): number=1:東 2:南 3:西 4:北 5:白 6:発 7:中
 */
public class Tile implements Comparable<Tile> {

    private static final String[] HONOR_NAMES = {"", "東", "南", "西", "北", "白", "発", "中"};

    private final TileType type;
    private final int number;

    public Tile(TileType type, int number) {
        this.type = type;
        this.number = number;
    }

    // --- ファクトリメソッド ---
    public static Tile man(int n)   { return new Tile(TileType.MAN,   n); }
    public static Tile pin(int n)   { return new Tile(TileType.PIN,   n); }
    public static Tile sou(int n)   { return new Tile(TileType.SOU,   n); }
    public static Tile honor(int n) { return new Tile(TileType.HONOR, n); }
    /** 東=1, 南=2, 西=3, 北=4 */
    public static Tile wind(int n)   { return honor(n); }
    /** 白=5, 発=6, 中=7 */
    public static Tile dragon(int n) { return honor(n + 4); }

    public TileType getType()   { return type; }
    public int      getNumber() { return number; }

    /** 幺九牌(1・9) */
    public boolean isTerminal() {
        return type.isNumberTile() && (number == 1 || number == 9);
    }

    /** 字牌 */
    public boolean isHonor() { return type == TileType.HONOR; }

    /** 幺九牌または字牌 */
    public boolean isTerminalOrHonor() { return isTerminal() || isHonor(); }

    /** 三元牌 (白/発/中) */
    public boolean isDragon() { return type == TileType.HONOR && number >= 5; }

    /** 風牌 */
    public boolean isWind() { return type == TileType.HONOR && number <= 4; }

    /** 緑一色の対象牌 (2s, 3s, 4s, 6s, 8s, 発) */
    public boolean isGreen() {
        if (type == TileType.SOU) {
            return number == 2 || number == 3 || number == 4 || number == 6 || number == 8;
        }
        return type == TileType.HONOR && number == 6; // 発
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tile)) return false;
        Tile t = (Tile) o;
        return type == t.type && number == t.number;
    }

    @Override
    public int hashCode() {
        return type.ordinal() * 10 + number;
    }

    @Override
    public int compareTo(Tile other) {
        if (this.type != other.type) return this.type.ordinal() - other.type.ordinal();
        return this.number - other.number;
    }

    @Override
    public String toString() {
        if (type == TileType.HONOR) return HONOR_NAMES[number];
        return number + type.getDisplay();
    }
}
