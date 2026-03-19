package mahjong.model;

/** 面子・雀頭の種類 */
public enum MeldType {
    SHUNTSU("順子"), // 連続した3枚
    KOUTSU("刻子"),  // 同じ牌3枚
    KANTSU("槓子"),  // 同じ牌4枚
    JANTAI("雀頭");  // 同じ牌2枚（頭）

    private final String display;

    MeldType(String display) { this.display = display; }

    public String getDisplay() { return display; }
}
