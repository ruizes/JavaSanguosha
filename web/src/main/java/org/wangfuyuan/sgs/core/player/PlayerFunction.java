package org.wangfuyuan.sgs.core.player;

import java.util.ArrayList;
import java.util.List;

import org.wangfuyuan.sgs.core.game.GameManager;

public class PlayerFunction {
    protected AbstractPlayer player;

    public PlayerFunction(AbstractPlayer p) {
        this.player = p;
    }

    public int getDistance(AbstractPlayer target) {
        List<AbstractPlayer> players = getAllPlayers();
        int playerIndex = -1;
        int targetIndex = -1;

        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) == player)
                playerIndex = i;
            if (players.get(i) == target)
                targetIndex = i;
        }

        if (playerIndex == -1 || targetIndex == -1)
            return 999;

        int distance = Math.abs(playerIndex - targetIndex);
        int maxDistance = players.size() / 2;
        if (distance > maxDistance) {
            distance = players.size() - distance;
        }

        return distance;
    }

    public int getAttackDistance() {
        int distance = player.getState().getAttDistance();
        return distance;
    }

    public int getDefenceDistance() {
        int distance = player.getState().getDefDistance();
        return distance;
    }

    public List<AbstractPlayer> getAllPlayers() {
        List<AbstractPlayer> result = new ArrayList<AbstractPlayer>();
        AbstractPlayer p = player;
        do {
            result.add(p);
            p = p.getNextPlayer();
        } while (p != player);
        return result;
    }

    public AbstractPlayer getLastPlayer() {
        AbstractPlayer p = player.getNextPlayer();
        while (p.getNextPlayer() != player) {
            p = p.getNextPlayer();
        }
        return p;
    }
}
