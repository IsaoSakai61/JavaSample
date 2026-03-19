package mahjong.yaku;

/**
 * 麻雀の役一覧。
 * closedHan: 門前の翻数
 * openHan  : 副露時の翻数 (-1 = 副露不可)
 */
public enum Yaku {

    // ===== 1翻 =====
    RIICHI          ("立直",          1, -1),
    IPPATSU         ("一発",          1, -1),
    MENZEN_TSUMO    ("門前清自摸和",  1, -1),
    TANYAO          ("断么九",        1,  1),
    PINFU           ("平和",          1, -1),
    IIPEIKO         ("一盃口",        1, -1),
    YAKUHAI_HAKU    ("役牌 白",       1,  1),
    YAKUHAI_HATSU   ("役牌 発",       1,  1),
    YAKUHAI_CHUN    ("役牌 中",       1,  1),
    YAKUHAI_ROUND   ("役牌 場風",     1,  1),
    YAKUHAI_SEAT    ("役牌 自風",     1,  1),

    // ===== 2翻 =====
    SANSHOKU_DOUJUN ("三色同順",      2,  1),
    ITTSU           ("一気通貫",      2,  1),
    CHIITOI         ("七対子",        2, -1),
    TOITOI          ("対々和",        2,  2),
    SANANKOU        ("三暗刻",        2,  2),
    CHANTA          ("混全帯么九",    2,  1),
    SANSHOKU_DOUKOU ("三色同刻",      2,  2),

    // ===== 3翻 =====
    HONITSU         ("混一色",        3,  2),
    JUNCHAN         ("純全帯么九",    3,  2),
    RYANPEIKO       ("二盃口",        3, -1),

    // ===== 6翻 =====
    CHINITSU        ("清一色",        6,  5),

    // ===== 役満 (13翻相当) =====
    KOKUSHI         ("国士無双",     13, -1),
    SUUANKOU        ("四暗刻",       13, -1),
    DAISANGEN       ("大三元",       13, 13),
    SHOUSUUSHII     ("小四喜",       13, 13),
    DAISUUSHII      ("大四喜",       26, 26), // ダブル役満
    TSUUIISOU       ("字一色",       13, 13),
    CHINROUTOU      ("清老頭",       13, 13),
    RYUUIISOU       ("緑一色",       13, 13),
    CHUUREN_POUTOU  ("九蓮宝燈",     13, -1),
    SUUKANTSU       ("四槓子",       13, 13),
    TENHOU          ("天和",         13, -1),
    CHIIHOU         ("地和",         13, -1);

    private final String displayName;
    private final int    closedHan;
    private final int    openHan;  // -1 = 副露不可

    Yaku(String displayName, int closedHan, int openHan) {
        this.displayName = displayName;
        this.closedHan   = closedHan;
        this.openHan     = openHan;
    }

    public String getDisplayName() { return displayName; }
    public int    getClosedHan()   { return closedHan; }
    public int    getOpenHan()     { return openHan; }
    public boolean isYakuman()     { return closedHan >= 13; }

    /**
     * 実際の翻数を返す。副露不可の役が副露時に適用されようとした場合は 0 を返す。
     */
    public int getHan(boolean isOpen) {
        if (isOpen && openHan < 0) return 0;
        return isOpen ? openHan : closedHan;
    }
}
