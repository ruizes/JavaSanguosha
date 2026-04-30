package org.wangfuyuan.sgs.family;

public enum FamilyRole {
    LEADER("\u65cf\u957f", 3),
    ELDER("\u65cf\u8001", 2),
    MEMBER("\u6210\u5458", 1);

    private String name;
    private int level;

    FamilyRole(String name, int level) {
        this.name = name;
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public boolean canManage() {
        return this.level >= 2;
    }

    public boolean isLeader() {
        return this == LEADER;
    }
}
