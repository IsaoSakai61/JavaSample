package mahjong.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 上がり手牌を表すクラス。
 * closedTiles: 手牌の非公開部分（和了牌を含む14枚 or 副露後の枚数）
 * openMelds  : 鳴きで作った面子（副露）
 */
public class Hand {

    private final List<Tile>  closedTiles; // 鳴き牌を除いた非公開牌（和了牌含む）
    private final List<Meld>  openMelds;   // 副露した面子
    private final Tile        winTile;     // 和了牌
    private final boolean     tsumo;       // ツモ和了か
    private final boolean     riichi;      // 立直宣言しているか
    private final boolean     ippatsu;     // 一発か
    private final int         roundWind;   // 場風 (1=東, 2=南, 3=西, 4=北)
    private final int         seatWind;    // 自風 (1=東, 2=南, 3=西, 4=北)

    private Hand(Builder b) {
        this.closedTiles = Collections.unmodifiableList(new ArrayList<>(b.closedTiles));
        this.openMelds   = Collections.unmodifiableList(new ArrayList<>(b.openMelds));
        this.winTile     = b.winTile;
        this.tsumo       = b.tsumo;
        this.riichi      = b.riichi;
        this.ippatsu     = b.ippatsu;
        this.roundWind   = b.roundWind;
        this.seatWind    = b.seatWind;
    }

    public List<Tile> getClosedTiles() { return closedTiles; }
    public List<Meld> getOpenMelds()   { return openMelds; }
    public Tile       getWinTile()     { return winTile; }
    public boolean    isTsumo()        { return tsumo; }
    public boolean    isRiichi()       { return riichi; }
    public boolean    isIppatsu()      { return ippatsu; }
    public int        getRoundWind()   { return roundWind; }
    public int        getSeatWind()    { return seatWind; }

    /** 門前手（副露なし）か */
    public boolean isMenzen() { return openMelds.isEmpty(); }

    // --- Builder ---
    public static class Builder {
        private final List<Tile>  closedTiles;
        private final List<Meld>  openMelds = new ArrayList<>();
        private final Tile        winTile;
        private boolean tsumo    = false;
        private boolean riichi   = false;
        private boolean ippatsu  = false;
        private int     roundWind = 1; // 東場
        private int     seatWind  = 1; // 東家

        /**
         * @param closedTiles 鳴き以外の手牌（和了牌を含む）
         * @param winTile     和了牌（closedTilesの中に含まれていること）
         */
        public Builder(List<Tile> closedTiles, Tile winTile) {
            this.closedTiles = closedTiles;
            this.winTile     = winTile;
        }

        public Builder openMeld(Meld m)   { openMelds.add(m); return this; }
        public Builder tsumo(boolean v)   { tsumo    = v; return this; }
        public Builder riichi(boolean v)  { riichi   = v; return this; }
        public Builder ippatsu(boolean v) { ippatsu  = v; return this; }
        public Builder roundWind(int v)   { roundWind = v; return this; }
        public Builder seatWind(int v)    { seatWind  = v; return this; }

        public Hand build() { return new Hand(this); }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        List<Tile> sorted = new ArrayList<>(closedTiles);
        Collections.sort(sorted);
        sb.append("手牌: ");
        for (Tile t : sorted) sb.append(t).append(" ");
        if (!openMelds.isEmpty()) {
            sb.append("| 副露: ");
            for (Meld m : openMelds) sb.append(m).append(" ");
        }
        sb.append("| 和了: ").append(winTile);
        sb.append(tsumo ? " (ツモ)" : " (ロン)");
        if (riichi)  sb.append(" [立直]");
        if (ippatsu) sb.append(" [一発]");
        return sb.toString();
    }
}
