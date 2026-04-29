package org.wangfuyuan.sgs.core.player;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.enums.Identity;
import org.wangfuyuan.sgs.core.game.GameManager;

public class PlayerAction {
    protected AbstractPlayer player;

    public PlayerAction(AbstractPlayer p) {
        this.player = p;
    }

    public void addHP(int num) {
        player.getState().curHP += num;
        if (player.getState().curHP > player.getInfo().maxHP) {
            player.getState().curHP = player.getInfo().maxHP;
        }
        player.getTrigger().afterAddHP();
    }

    public void loseHP(int num, AbstractPlayer murderer) {
        int hp = player.getState().getCurHP();
        hp -= num;
        player.getState().setCurHP(hp);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "受到" + num + "点伤害");
        player.refreshView();

        while (player.getState().getCurHP() <= 0) {
            if (player.getRequest().requestTao()) {
                player.getAction().taoSave(player);
                if (player.getState().getCurHP() > 0) {
                    return;
                } else {
                    continue;
                }
            }

            List<AbstractPlayer> list = player.getFunction().getAllPlayers();
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getRequest().requestTao()) {
                    player.getAction().taoSave(player);
                    if (player.getState().getCurHP() > 0)
                        break;
                }
            }
            player.getAction().dead(murderer);
            return;
        }

        this.player.getTrigger().afterLoseHP(murderer);
        player.refreshView();
        if (murderer != null)
            murderer.refreshView();
    }

    public boolean sha(AbstractPlayer p) {
        boolean flag = false;
        if (!p.getRequest().requestShan()) {
            p.getAction().loseHP(1 + player.getState().getExtDamage(), player);
            flag = true;
        }
        player.getState().setUsedSha(true);
        player.getTrigger().afterSha();
        return flag;
    }

    public void tao() {
        player.getAction().addHP(1);
        player.getTrigger().afterAddHP();
    }

    public void addCardToHandCard(AbstractCard c) {
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "获得了" + c.toString());
        player.getState().getCardList().add(c);
        player.getTrigger().afterGetHandCard();
    }

    public void addOneCardFromList() {
        player.getState().getCardList().add(
                GameManager.getInstance().getOneCard());
        player.getTrigger().afterGetHandCard();
    }

    public void removeCard(int index) {
        player.getState().getCardList().remove(index);
        player.getTrigger().afterLoseHandCard();
    }

    public void removeCard(AbstractCard c) {
        player.getState().getCardList().remove(c);
        player.getTrigger().afterLoseHandCard();
    }

    public void dead(AbstractPlayer murderer) {
        GameManager.getInstance().getPlayerList().remove(player);
        player.getState().setDead(true);
        player.getState().setCurHP(0);

        for (AbstractCard c : player.getState().getCardList()) {
            GameManager.getInstance().addToGcList(c);
        }
        player.getState().getCardList().clear();

        player.getFunction().getLastPlayer().setNextPlayer(
                player.getNextPlayer());

        if (player.getState().getId() == Identity.ZHUGONG) {
            if (getFanZei() > 0) {
                GameManager.getInstance().gameOver("反贼获胜");
            } else {
                GameManager.getInstance().gameOver("内奸获胜");
            }
            return;
        }

        if (player.getState().getId() == Identity.FANZEI
                || player.getState().getId() == Identity.NEIJIAN) {
            int alive = getFanZeiOrNeiJian();
            if (alive == 0) {
                GameManager.getInstance().gameOver("主公获胜");
                return;
            }
        }

        player.getTrigger().afterDead();

        if (murderer != null) {
            if (player.getState().getId() == Identity.FANZEI) {
                for (int i = 0; i < 3; i++) {
                    murderer.getAction().addOneCardFromList();
                }
            }

            if (player.getState().getId() == Identity.ZHONGCHEN
                    && murderer.getState().getId() == Identity.ZHUGONG) {
                murderer.getState().getCardList().clear();
                murderer.getState().getEquipment().removeALL();
            }
            player.refreshView();
            murderer.refreshView();
        }

        if (player.getStageNum() != PlayerIF.STAGE_END) {
            player.getNextPlayer().process();
        }
    }

    private int getFanZeiOrNeiJian() {
        int alive = 0;
        for (AbstractPlayer p : GameManager.getInstance().getPlayerList()) {
            if (p.getState().getId() == Identity.FANZEI
                    || p.getState().getId() == Identity.NEIJIAN) {
                alive++;
            }
        }
        return alive;
    }

    private int getFanZei() {
        int alive = 0;
        for (AbstractPlayer p : GameManager.getInstance().getPlayerList()) {
            if (p.getState().getId() == Identity.FANZEI) {
                alive++;
            }
        }
        return alive;
    }

    public void taoSave(AbstractPlayer p) {
        player.getAction().tao();
        player.getTrigger().afterAddHP();
    }

    public boolean jueDou(AbstractPlayer p) {
        if (p.getRequest().requestSha()) {
            return true;
        } else {
            p.getAction().loseHP(1 + player.getState().getExtDamage(), player);
            return false;
        }
    }
}
