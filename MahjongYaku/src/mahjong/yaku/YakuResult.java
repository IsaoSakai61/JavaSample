package mahjong.yaku;

/** 役の判定結果（役名と翻数） */
public class YakuResult {

    private final Yaku yaku;
    private final int  han;

    public YakuResult(Yaku yaku, int han) {
        this.yaku = yaku;
        this.han  = han;
    }

    public Yaku getYaku() { return yaku; }
    public int  getHan()  { return han; }

    @Override
    public String toString() {
        if (han >= 13) return String.format("%-12s [役満]", yaku.getDisplayName());
        if (han == 26) return String.format("%-12s [ダブル役満]", yaku.getDisplayName());
        return String.format("%-12s %d翻", yaku.getDisplayName(), han);
    }
}
