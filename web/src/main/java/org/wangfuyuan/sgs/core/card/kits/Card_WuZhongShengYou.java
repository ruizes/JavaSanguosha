package org.wangfuyuan.sgs.core.card.kits;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_WuZhongShengYou extends AbstractCard {
    public Card_WuZhongShengYou() {
        super();
        this.name = "无中生有";
        this.type = Const_Game.WUZHONGSHENGYOU;
        this.targetType = Const_Game.NONE;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        p.getAction().addOneCardFromList();
        p.getAction().addOneCardFromList();
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
