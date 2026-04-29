package org.wangfuyuan.sgs.core.player;

public class PlayerTrigger {
    protected AbstractPlayer player;

    public PlayerTrigger(AbstractPlayer p) {
        this.player = p;
    }

    public void afterAddHP() {
    }

    public void afterLoseHP(AbstractPlayer murderer) {
    }

    public void afterSha() {
    }

    public void afterGetHandCard() {
    }

    public void afterLoseHandCard() {
    }

    public void afterLoadEquipmentCard() {
    }

    public void afterDead() {
    }
}
