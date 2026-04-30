package org.wangfuyuan.sgs.family;

public enum FamilyRole {
    LEADER("族长", 3),
    ELDER("族老", 2),
    MEMBER("成员", 1);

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
