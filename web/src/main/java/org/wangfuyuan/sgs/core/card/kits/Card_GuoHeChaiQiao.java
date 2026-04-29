package org.wangfuyuan.sgs.core.card.kits;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_GuoHeChaiQiao extends AbstractCard {
    public Card_GuoHeChaiQiao() {
        super();
        this.name = "过河拆桥";
        this.type = Const_Game.GUOHECHAIQIAO;
        this.targetType = Const_Game.SELECT;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        if (players != null && !players.isEmpty()) {
            Player target = players.get(0);
            if (!target.getState().getCardList().isEmpty()) {
                int index = (int) (Math.random() * target.getState().getCardList().size());
                target.getAction().removeCard(index);
            }
        }
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
