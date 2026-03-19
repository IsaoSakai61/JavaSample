package mahjong.model;

/** 牌の種類 */
public enum TileType {
    MAN("萬"),   // 萬子 1-9
    PIN("筒"),   // 筒子 1-9
    SOU("索"),   // 索子 1-9
    HONOR("字"); // 字牌 1-7 (1-4:風牌, 5-7:三元牌)

    private final String display;

    TileType(String display) { this.display = display; }

    public String getDisplay() { return display; }

    public boolean isNumberTile() {
        return this == MAN || this == PIN || this == SOU;
    }
}
