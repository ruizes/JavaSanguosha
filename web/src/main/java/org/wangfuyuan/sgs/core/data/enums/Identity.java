package org.wangfuyuan.sgs.core.data.enums;

public enum Identity {
    ZHUGONG("主公"),
    ZHONGCHEN("忠臣"),
    FANZEI("反贼"),
    NEIJIAN("内奸");

    private final String name;

    Identity(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
