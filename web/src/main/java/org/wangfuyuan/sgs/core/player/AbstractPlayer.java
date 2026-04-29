package org.wangfuyuan.sgs.core.player;

import java.util.ArrayList;
import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.data.enums.Country;
import org.wangfuyuan.sgs.core.game.GameEvent;
import org.wangfuyuan.sgs.core.game.GameManager;
import org.wangfuyuan.sgs.core.skill.SkillIF;

public abstract class AbstractPlayer implements PlayerIF {
    protected PlayerInfo info;
    protected PlayerState state;
    protected PlayerProcess process;
    protected PlayerAction action;
    protected PlayerRequest request;
    protected PlayerTrigger trigger;
    protected PlayerFunction function;
    protected AbstractPlayer nextPlayer;
    protected boolean isSkip = true;
    protected int stageNum = STAGE_END;

    public AbstractPlayer() {
        info = new PlayerInfo();
        initial();
    }

    protected void initial() {
        state = new PlayerState(info);
        action = new PlayerAction(this);
        request = new PlayerRequest(this);
        trigger = new PlayerTrigger(this);
        process = new PlayerProcess(this);
        function = new PlayerFunction(this);
    }

    @Override
    public void process() {
        GameManager.getInstance().notifyViewRefresh();
        process.start();
    }

    public abstract void loadSkills(String name);

    public void refreshView() {
        GameManager.getInstance().notifyPlayerUpdate(this);
    }

    public void updateCards() {
        GameManager.getInstance().notifyPlayerCardsUpdate(this);
    }

    public AbstractCard toSelectCard(List<AbstractCard> list) {
        if (getState().isAI()) {
            int n = (int) (Math.random() * list.size());
            return list.get(n);
        } else {
            getState().setSelectCard(null);
            GameEvent event = new GameEvent(GameEvent.EventType.SELECT_CARD, this);
            event.setData("cardList", list);
            GameManager.getInstance().fireEvent(event);
            
            while (getState().getSelectCard() == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return getState().getSelectCard();
        }
    }

    public boolean hasCard(int type) {
        for (int i = 0; i < getState().getCardList().size(); i++) {
            if (getState().getCardList().get(i).getType() == type)
                return true;
        }
        return false;
    }

    public List<AbstractPlayer> getSameCountryPlayers() {
        List<AbstractPlayer> result = new ArrayList<AbstractPlayer>();
        AbstractPlayer p = getNextPlayer();
        while (p != this) {
            if (p.getInfo().getCountry() == getInfo().getCountry()) {
                result.add(p);
            }
            p = p.getNextPlayer();
        }
        return result;
    }

    public void setRequest(boolean isRequest, int type) {
        getState().setRequest(isRequest);
        getRequest().setCurType(type);
    }

    public PlayerInfo getInfo() {
        return info;
    }

    public void setInfo(PlayerInfo info) {
        this.info = info;
    }

    public PlayerState getState() {
        return state;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }

    public PlayerAction getAction() {
        return action;
    }

    public void setAction(PlayerAction action) {
        this.action = action;
    }

    public PlayerRequest getRequest() {
        return request;
    }

    public void setRequest(PlayerRequest request) {
        this.request = request;
    }

    public PlayerTrigger getTrigger() {
        return trigger;
    }

    public void setTrigger(PlayerTrigger trigger) {
        this.trigger = trigger;
    }

    public AbstractPlayer getNextPlayer() {
        return nextPlayer;
    }

    public void setNextPlayer(AbstractPlayer nextPlayer) {
        this.nextPlayer = nextPlayer;
    }

    public boolean isSkip() {
        return isSkip;
    }

    public void setSkip(boolean skip) {
        isSkip = skip;
    }

    public PlayerProcess getProcess() {
        return process;
    }

    public void setProcess(PlayerProcess process) {
        this.process = process;
    }

    public int getStageNum() {
        return stageNum;
    }

    public void setStageNum(int stageNum) {
        this.stageNum = stageNum;
    }

    public PlayerFunction getFunction() {
        return function;
    }

    public void setFunction(PlayerFunction function) {
        this.function = function;
    }
}
