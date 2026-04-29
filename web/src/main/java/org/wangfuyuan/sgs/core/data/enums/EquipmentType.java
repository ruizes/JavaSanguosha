package org.wangfuyuan.sgs.core.data.enums;

public enum EquipmentType {
    WEAPON("武器"),
    ARMOR("防具"),
    ATT_HORSE("进攻马"),
    DEF_HORSE("防御马");

    private final String name;

    EquipmentType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
