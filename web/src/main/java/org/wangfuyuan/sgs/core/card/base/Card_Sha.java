package org.wangfuyuan.sgs.core.card.base;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_Sha extends AbstractCard {
    public Card_Sha() {
        super();
        this.name = "杀";
        this.type = Const_Game.SHA;
        this.targetType = Const_Game.SELECT;
        this.needRange = true;
    }

    @Override
    public void use(Player p, List<Player> players) {
        if (players != null && !players.isEmpty()) {
            Player target = players.get(0);
            p.getAction().sha(target);
        }
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
