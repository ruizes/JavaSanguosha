package org.wangfuyuan.sgs.core.card.base;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_Shan extends AbstractCard {
    public Card_Shan() {
        super();
        this.name = "闪";
        this.type = Const_Game.SHAN;
        this.targetType = Const_Game.NONE;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
