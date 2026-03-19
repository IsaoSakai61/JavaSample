package mahjong.analyzer;

import mahjong.model.Meld;
import mahjong.model.MeldType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 手牌の分解結果（面子＋雀頭の1通り）
 */
public class HandDecomposition {

    private final List<Meld> melds;      // 雀頭1 + 面子4 (副露を含む)
    private final boolean    chiitoi;    // 七対子
    private final boolean    kokushi;    // 国士無双

    public HandDecomposition(List<Meld> melds, boolean chiitoi, boolean kokushi) {
        this.melds   = new ArrayList<>(melds);
        this.chiitoi = chiitoi;
        this.kokushi = kokushi;
    }

    public List<Meld> getMelds()    { return melds; }
    public boolean    isChiitoi()   { return chiitoi; }
    public boolean    isKokushi()   { return kokushi; }

    /** 雀頭を返す */
    public Meld getJantai() {
        return melds.stream().filter(Meld::isJantai).findFirst().orElse(null);
    }

    /** 面子（雀頭を除く）を返す */
    public List<Meld> getMentsu() {
        return melds.stream().filter(m -> !m.isJantai()).collect(Collectors.toList());
    }

    @Override
    public String toString() {
        if (kokushi) return "[国士無双]";
        if (chiitoi) return "[七対子] " + melds;
        return melds.stream().map(Meld::toString).collect(Collectors.joining(" "));
    }
}
