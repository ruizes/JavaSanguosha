package org.wangfuyuan.sgs.core.card.kits;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_JueDou extends AbstractCard {
    public Card_JueDou() {
        super();
        this.name = "决斗";
        this.type = Const_Game.JUEDOU;
        this.targetType = Const_Game.SELECT;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        if (players != null && !players.isEmpty()) {
            Player target = players.get(0);
            p.getAction().jueDou(target);
        }
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
