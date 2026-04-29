package org.wangfuyuan.sgs.core.player;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;

public class PlayerRequest {
    protected AbstractPlayer player;
    protected int curType;

    public PlayerRequest(AbstractPlayer p) {
        this.player = p;
    }

    public boolean requestTao() {
        if (player.getState().isAI()) {
            return false;
        }
        return false;
    }

    public boolean requestShan() {
        if (player.getState().isAI()) {
            for (AbstractCard c : player.getState().getCardList()) {
                if (c.getType() == Const_Game.SHAN) {
                    c.requestUse(player, null);
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public boolean requestSha() {
        if (player.getState().isAI()) {
            for (AbstractCard c : player.getState().getCardList()) {
                if (c.getType() == Const_Game.SHA) {
                    c.requestUse(player, null);
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public int getCurType() {
        return curType;
    }

    public void setCurType(int curType) {
        this.curType = curType;
    }
}
