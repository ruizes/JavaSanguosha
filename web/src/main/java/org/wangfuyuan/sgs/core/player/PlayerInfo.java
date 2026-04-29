package org.wangfuyuan.sgs.core.player;

import java.util.ArrayList;
import java.util.List;

import org.wangfuyuan.sgs.core.data.enums.Country;
import org.wangfuyuan.sgs.core.skill.SkillIF;

public class PlayerInfo {
    protected String name;
    protected int maxHP;
    protected boolean sex;
    protected Country country;
    protected String headImgName;
    protected List<Integer> immuneCard = new ArrayList<Integer>();
    protected List<String> skillName = new ArrayList<String>();
    protected List<String> lockingSkill = new ArrayList<String>();

    public PlayerInfo() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public void setMaxHP(int maxHP) {
        this.maxHP = maxHP;
    }

    public boolean isSex() {
        return sex;
    }

    public void setSex(boolean sex) {
        this.sex = sex;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public String getHeadImgName() {
        return headImgName;
    }

    public void setHeadImgName(String headImgName) {
        this.headImgName = headImgName;
    }

    public List<Integer> getImmuneCard() {
        return immuneCard;
    }

    public void setImmuneCard(List<Integer> immuneCard) {
        this.immuneCard = immuneCard;
    }

    public List<String> getSkillName() {
        return skillName;
    }

    public void setSkillName(List<String> skillName) {
        this.skillName = skillName;
    }

    public List<String> getLockingSkill() {
        return lockingSkill;
    }

    public void setLockingSkill(List<String> lockingSkill) {
        this.lockingSkill = lockingSkill;
    }
}
