package org.wangfuyuan.sgs.core.player;

import java.util.ArrayList;
import java.util.List;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.data.enums.Identity;
import org.wangfuyuan.sgs.core.data.types.EquipmentStructure;
import org.wangfuyuan.sgs.core.skill.LockingSkillIF;
import org.wangfuyuan.sgs.core.skill.SkillIF;

public class PlayerState {
    protected Identity id;
    protected int curHP;
    protected boolean isDead;
    protected List<AbstractCard> cardList;
    protected List<Integer> immuneCards;
    protected boolean isAI;
    protected EquipmentStructure equipment;
    protected List<AbstractCard> checkedCardList;
    protected List<AbstractCard> usedCard;
    protected int attDistance;
    protected int defDistance;
    protected List<SkillIF> skill;
    protected List<LockingSkillIF> lockingSkill;
    protected int extDamage;
    protected boolean usedSha;
    protected boolean isRequest;
    protected int res;
    protected AbstractCard selectCard;

    public PlayerState(PlayerInfo info) {
        cardList = new ArrayList<AbstractCard>();
        equipment = new EquipmentStructure();
        checkedCardList = new ArrayList<AbstractCard>();
        usedCard = new ArrayList<AbstractCard>();
        skill = new ArrayList<SkillIF>();
        lockingSkill = new ArrayList<LockingSkillIF>();
        attDistance = 1;
        defDistance = 0;
        extDamage = 0;
        curHP = info.getMaxHP();
        immuneCards = new ArrayList<Integer>(info.getImmuneCard());
    }

    public void reset() {
    }

    public boolean hasDelayKit(int type) {
        for (AbstractCard c : checkedCardList) {
            if (c.getType() == type) {
                return true;
            }
        }
        return false;
    }

    public void attChange(int n) {
        attDistance += n;
    }

    public void defChange(int n) {
        defDistance += n;
    }

    public Identity getId() {
        return id;
    }

    public void setId(Identity id) {
        this.id = id;
    }

    public int getCurHP() {
        return curHP;
    }

    public void setCurHP(int curHP) {
        this.curHP = curHP;
    }

    public boolean isDead() {
        return isDead;
    }

    public void setDead(boolean dead) {
        isDead = dead;
    }

    public List<AbstractCard> getCardList() {
        return cardList;
    }

    public void setCardList(List<AbstractCard> cardList) {
        this.cardList = cardList;
    }

    public List<Integer> getImmuneCards() {
        return immuneCards;
    }

    public void setImmuneCards(List<Integer> immuneCards) {
        this.immuneCards = immuneCards;
    }

    public boolean isAI() {
        return isAI;
    }

    public void setAI(boolean AI) {
        isAI = AI;
    }

    public EquipmentStructure getEquipment() {
        return equipment;
    }

    public void setEquipment(EquipmentStructure equipment) {
        this.equipment = equipment;
    }

    public List<AbstractCard> getCheckedCardList() {
        return checkedCardList;
    }

    public void setCheckedCardList(List<AbstractCard> checkedCardList) {
        this.checkedCardList = checkedCardList;
    }

    public List<AbstractCard> getUsedCard() {
        return usedCard;
    }

    public void setUsedCard(List<AbstractCard> usedCard) {
        this.usedCard = usedCard;
    }

    public int getAttDistance() {
        return attDistance;
    }

    public void setAttDistance(int attDistance) {
        this.attDistance = attDistance;
    }

    public int getDefDistance() {
        return defDistance;
    }

    public void setDefDistance(int defDistance) {
        this.defDistance = defDistance;
    }

    public List<SkillIF> getSkill() {
        return skill;
    }

    public void setSkill(List<SkillIF> skill) {
        this.skill = skill;
    }

    public List<LockingSkillIF> getLockingSkill() {
        return lockingSkill;
    }

    public void setLockingSkill(List<LockingSkillIF> lockingSkill) {
        this.lockingSkill = lockingSkill;
    }

    public int getExtDamage() {
        return extDamage;
    }

    public void setExtDamage(int extDamage) {
        this.extDamage = extDamage;
    }

    public boolean isUsedSha() {
        return usedSha;
    }

    public void setUsedSha(boolean usedSha) {
        this.usedSha = usedSha;
    }

    public boolean isRequest() {
        return isRequest;
    }

    public void setRequest(boolean request) {
        isRequest = request;
    }

    public int getRes() {
        return res;
    }

    public void setRes(int res) {
        this.res = res;
    }

    public AbstractCard getSelectCard() {
        return selectCard;
    }

    public void setSelectCard(AbstractCard selectCard) {
        this.selectCard = selectCard;
    }
}
