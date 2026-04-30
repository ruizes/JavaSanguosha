package org.wangfuyuan.sgs.family;

import java.util.Date;

public class FamilyMember {
    private String playerId;
    private String playerName;
    private FamilyRole role;
    private Date joinTime;
    private int contribution;
    private boolean online;

    public FamilyMember(String playerId, String playerName, FamilyRole role) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.role = role;
        this.joinTime = new Date();
        this.contribution = 0;
        this.online = false;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public FamilyRole getRole() {
        return role;
    }

    public void setRole(FamilyRole role) {
        this.role = role;
    }

    public Date getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(Date joinTime) {
        this.joinTime = joinTime;
    }

    public int getContribution() {
        return contribution;
    }

    public void setContribution(int contribution) {
        this.contribution = contribution;
    }

    public void addContribution(int amount) {
        this.contribution += amount;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean canManageFamily() {
        return role.canManage();
    }

    public boolean isLeader() {
        return role.isLeader();
    }
}
