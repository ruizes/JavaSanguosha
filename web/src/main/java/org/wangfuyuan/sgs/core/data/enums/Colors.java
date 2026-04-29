package org.wangfuyuan.sgs.core.data.enums;

public enum Colors {
    HEITAO("黑桃", 1),
    HONGXIN("红桃", 2),
    FANGKUAI("方块", 3),
    MEIHUA("梅花", 4);

    private final String name;
    private final int value;

    Colors(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public int getValue() {
        return value;
    }

    public static Colors fromValue(int value) {
        for (Colors color : values()) {
            if (color.value == value) {
                return color;
            }
        }
        return HEITAO;
    }

    @Override
    public String toString() {
        return name;
    }
}
