package org.wangfuyuan.sgs.core.player;

public interface PlayerIF {
    public static final int STAGE_BEGIN = 1;
    public static final int STAGE_CHECK = 2;
    public static final int STAGE_ADDCARDS = 3;
    public static final int STAGE_USECARDS = 4;
    public static final int STAGE_THROWCRADS = 5;
    public static final int STAGE_END = 6;

    void loadSkills(String name);

    void process();

    void refreshView();
}
