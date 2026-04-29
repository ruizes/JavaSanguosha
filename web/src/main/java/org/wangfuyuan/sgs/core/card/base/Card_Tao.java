package org.wangfuyuan.sgs.core.card.base;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_Tao extends AbstractCard {
    public Card_Tao() {
        super();
        this.name = "桃";
        this.type = Const_Game.TAO;
        this.targetType = Const_Game.NONE;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        p.getAction().tao();
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        p.getAction().tao();
        return true;
    }
}
