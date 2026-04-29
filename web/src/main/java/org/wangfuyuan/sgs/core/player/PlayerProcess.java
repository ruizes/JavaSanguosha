package org.wangfuyuan.sgs.core.player;

import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.game.GameManager;
import org.wangfuyuan.sgs.core.skill.SkillIF;

public class PlayerProcess {
    protected AbstractPlayer player;
    protected boolean isSkilling;
    protected boolean canUseCard = true;

    public PlayerProcess(AbstractPlayer p) {
        this.player = p;
    }

    public void start() {
        init();
        stage_begin();
        stage_check();
        stage_addCards();
        stage_useCards();
        stage_throwCrads();
        stage_end();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        pass();
    }

    private void init() {
        player.setSkip(false);
        player.getState().setExtDamage(0);
        player.getState().setUsedSha(false);
        player.getState().getEquipment().initAll();

        List<SkillIF> skills = player.getState().getSkill();
        if (!skills.isEmpty()) {
            for (int i = 0; i < skills.size(); i++) {
                skills.get(i).init();
            }
        }
    }

    public void stage_begin() {
        player.setStageNum(PlayerIF.STAGE_BEGIN);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "开始");
        player.refreshView();
    }

    public void stage_check() {
        player.setStageNum(PlayerIF.STAGE_CHECK);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "判定");
    }

    public void stage_addCards() {
        player.setStageNum(PlayerIF.STAGE_ADDCARDS);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "摸牌");

        player.getAction().addOneCardFromList();
        player.getAction().addOneCardFromList();

        player.refreshView();
    }

    public void stage_useCards() {
        if (!canUseCard) {
            canUseCard = true;
            return;
        }

        if (player.getState().isAI) {
            stage_useCardsAI();
            return;
        }

        player.setStageNum(PlayerIF.STAGE_USECARDS);
        player.refreshView();
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "出牌");

        while (!player.isSkip()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (GameManager.getInstance().isGameOver()) {
                break;
            }
        }
    }

    private void stage_useCardsAI() {
        player.setSkip(true);
    }

    public void stage_throwCrads() {
        if (player.getState().isAI) {
            stage_throwCradsAI();
            return;
        }

        player.setStageNum(PlayerIF.STAGE_THROWCRADS);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "弃牌");
        player.refreshView();

        if (player.getState().getCardList().size() <= player.getState()
                .getCurHP())
            return;

        player.setSkip(true);
    }

    private void stage_throwCradsAI() {
        int needThrow = player.getState().getCardList().size()
                - player.getState().getCurHP();
        for (int i = 0; i < needThrow && player.getState().getCardList().size() > 0; i++) {
            AbstractCard c = player.getState().getCardList().get(0);
            c.throwIt(player);
        }
    }

    public void stage_end() {
        player.setStageNum(PlayerIF.STAGE_END);
        GameManager.getInstance().addMessage(
                player.getInfo().getName() + "结束");
    }

    private void pass() {
        if (GameManager.getInstance().isGameOver()) {
            return;
        }

        System.out.println(player.getInfo().getName() + " pass");

        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        GameManager.getInstance().notifyViewRefresh();
        player.getNextPlayer().process();
    }

    public boolean isSkilling() {
        return isSkilling;
    }

    public void setSkilling(boolean isSkilling) {
        this.isSkilling = isSkilling;
    }

    public boolean isCanUseCard() {
        return canUseCard;
    }

    public void setCanUseCard(boolean canUseCard) {
        this.canUseCard = canUseCard;
    }
}
