package org.wangfuyuan.sgs.core.data.enums;

public enum Country {
    WEI("魏"),
    SHU("蜀"),
    WU("吴"),
    QUN("群");

    private final String name;

    Country(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
