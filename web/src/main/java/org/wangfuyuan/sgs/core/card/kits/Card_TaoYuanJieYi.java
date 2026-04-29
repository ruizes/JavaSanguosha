package org.wangfuyuan.sgs.core.card.kits;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.player.Player;

public class Card_TaoYuanJieYi extends AbstractCard {
    public Card_TaoYuanJieYi() {
        super();
        this.name = "桃园结义";
        this.type = Const_Game.TAOYUANJIEYI;
        this.targetType = Const_Game.AOE;
        this.needRange = false;
    }

    @Override
    public void use(Player p, List<Player> players) {
        if (players != null) {
            for (Player player : players) {
                if (!player.getState().isDead()
                        && player.getState().getCurHP() < player.getInfo().getMaxHP()) {
                    player.getAction().addHP(1);
                }
            }
        }
    }

    @Override
    public boolean requestUse(Player p, List<Player> players) {
        return true;
    }
}
