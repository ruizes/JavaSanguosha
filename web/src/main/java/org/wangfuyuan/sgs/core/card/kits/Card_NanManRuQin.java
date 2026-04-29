package org.wangfuyuan.sgs.core.card.kits;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_NanManRuQin extends AbstractCard {
    public Card_NanManRuQin() {
        super();
        this.name = "南蛮入侵";
        this.type = Const_Game.NANMANRUQIN;
        this.targetType = Const_Game.AOE;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        if (players != null) {
            for (Player player : players) {
                if (player != p && !player.getState().isDead()) {
                    if (!player.getRequest().requestSha()) {
                        player.getAction().loseHP(1, p);
                    }
                }
            }
        }
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
