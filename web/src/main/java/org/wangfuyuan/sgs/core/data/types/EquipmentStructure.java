package org.wangfuyuan.sgs.core.data.types;

import org.wangfuyuan.sgs.core.data.enums.EquipmentType;

public class EquipmentStructure {
    private Object weapon;
    private Object armor;
    private Object attHorse;
    private Object defHorse;

    public EquipmentStructure() {
    }

    public void initAll() {
        weapon = null;
        armor = null;
        attHorse = null;
        defHorse = null;
    }

    public void removeALL() {
        weapon = null;
        armor = null;
        attHorse = null;
        defHorse = null;
    }

    public Object getWeapon() {
        return weapon;
    }

    public void setWeapon(Object weapon) {
        this.weapon = weapon;
    }

    public Object getArmor() {
        return armor;
    }

    public void setArmor(Object armor) {
        this.armor = armor;
    }

    public Object getAttHorse() {
        return attHorse;
    }

    public void setAttHorse(Object attHorse) {
        this.attHorse = attHorse;
    }

    public Object getDefHorse() {
        return defHorse;
    }

    public void setDefHorse(Object defHorse) {
        this.defHorse = defHorse;
    }

    public Object getEquipment(EquipmentType type) {
        switch (type) {
            case WEAPON:
                return weapon;
            case ARMOR:
                return armor;
            case ATT_HORSE:
                return attHorse;
            case DEF_HORSE:
                return defHorse;
            default:
                return null;
        }
    }
}
