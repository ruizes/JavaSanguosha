package org.wangfuyuan.sgs.core.card;

import java.util.List;

import org.wangfuyuan.sgs.core.player.Player;

public interface CardIF {
    public static final String HEITAO_FN = "color_heitao";
    public static final String HONGXIN_FN = "color_hongxin";
    public static final String MEIHUA_FN = "color_meihua";
    public static final String FANGKUAI_FN = "color_fangkuai";

    public static final int AOE = 0;
    public static final int SELECT = 1;
    public static final int NONE = 2;

    void use(Player p, List<Player> players);

    boolean requestUse(Player p, List<Player> players);

    void throwIt(Player p);

    void passToPlayer(Player fromP, Player receiverP);

    boolean isNeedRange();
}
