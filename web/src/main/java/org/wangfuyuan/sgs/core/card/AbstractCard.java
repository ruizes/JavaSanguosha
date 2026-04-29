package org.wangfuyuan.sgs.core.card;

import java.util.List;

import org.wangfuyuan.sgs.core.data.enums.Colors;
import org.wangfuyuan.sgs.core.player.Player;

public abstract class AbstractCard implements CardIF {
    protected int id;
    protected int number;
    protected Colors color;
    protected String name;
    protected int type;
    protected int targetType;
    protected boolean needRange;
    protected String colorImgName;
    protected String cardImgName;
    protected String effectImageName;

    public AbstractCard() {
    }

    public AbstractCard(int id, int number, Colors color) {
        this.id = id;
        this.number = number;
        this.color = color;
    }

    public AbstractCard(int id, int number, Colors color, String name,
            int type, int targetType, boolean needRange) {
        this.id = id;
        this.number = number;
        this.color = color;
        this.name = name;
        this.type = type;
        this.targetType = targetType;
        this.needRange = needRange;
    }

    public abstract void use(Player p, List<Player> players);

    public abstract boolean requestUse(Player p, List<Player> players);

    public void throwIt(Player p) {
        p.getAction().removeCard(this);
    }

    public void passToPlayer(Player fromP, Player receiverP) {
        fromP.getAction().removeCard(this);
        receiverP.getAction().addCardToHandCard(this);
    }

    public boolean isInRange(Player user, Player target) {
        int p2p = user.getFunction().getDistance(target);
        int att = user.getFunction().getAttackDistance();
        int def = target.getFunction().getDefenceDistance();
        return (att - def) >= p2p;
    }

    public String getNumberToString() {
        switch (number) {
            case 1:
                return "A";
            case 11:
                return "J";
            case 12:
                return "Q";
            case 13:
                return "K";
            default:
                return String.valueOf(number);
        }
    }

    @Override
    public String toString() {
        return this.color.toString() + this.getNumberToString() + this.getName();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public Colors getColor() {
        return color;
    }

    public void setColor(Colors color) {
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getTargetType() {
        return targetType;
    }

    public void setTargetType(int targetType) {
        this.targetType = targetType;
    }

    public boolean isNeedRange() {
        return needRange;
    }

    public void setNeedRange(boolean needRange) {
        this.needRange = needRange;
    }

    public String getColorImgName() {
        return colorImgName;
    }

    public void setColorImgName(String colorImgName) {
        this.colorImgName = colorImgName;
    }

    public String getCardImgName() {
        return cardImgName;
    }

    public void setCardImgName(String cardImgName) {
        this.cardImgName = cardImgName;
    }

    public String getEffectImageName() {
        return effectImageName;
    }

    public void setEffectImageName(String effectImageName) {
        this.effectImageName = effectImageName;
    }
}
