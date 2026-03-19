package mahjong.model;

import java.util.ArrayList;
import java.util.List;

/** 面子または雀頭 */
public class Meld {

    private final MeldType type;
    private final List<Tile> tiles;
    private final boolean open; // 鳴き牌か

    public Meld(MeldType type, List<Tile> tiles, boolean open) {
        this.type  = type;
        this.tiles = new ArrayList<>(tiles);
        this.open  = open;
    }

    public MeldType   getType()     { return type; }
    public List<Tile> getTiles()    { return tiles; }
    public boolean    isOpen()      { return open; }

    /** 面子の基準牌（最初の牌） */
    public Tile getBaseTile() { return tiles.get(0); }

    public boolean isShuntsu() { return type == MeldType.SHUNTSU; }
    public boolean isKoutsu()  { return type == MeldType.KOUTSU; }
    public boolean isKantsu()  { return type == MeldType.KANTSU; }
    public boolean isJantai()  { return type == MeldType.JANTAI; }

    /** 老頭牌または字牌を含むか */
    public boolean containsTerminalOrHonor() {
        return tiles.stream().anyMatch(Tile::isTerminalOrHonor);
    }

    /** 全牌が老頭牌または字牌か */
    public boolean allTerminalOrHonor() {
        return tiles.stream().allMatch(Tile::isTerminalOrHonor);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(type.getDisplay()).append("[");
        for (Tile t : tiles) sb.append(t);
        sb.append("]");
        if (open) sb.append("(鳴)");
        return sb.toString();
    }
}
