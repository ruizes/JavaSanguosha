package org.wangfuyuan.sgs.family;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class FamilyBattle {
    private String battleId;
    private BattleTeam team1;
    private BattleTeam team2;
    private Date startTime;
    private Date endTime;
    private String winnerFamilyId;
    private String winnerFamilyName;
    private BattleStatus status;
    private List<String> battleLog;

    public enum BattleStatus {
        WAITING, IN_PROGRESS, FINISHED
    }

    public FamilyBattle(BattleTeam team1, BattleTeam team2) {
        this.battleId = "battle_" + System.currentTimeMillis();
        this.team1 = team1;
        this.team2 = team2;
        this.status = BattleStatus.WAITING;
        this.battleLog = new ArrayList<String>();
    }

    public void startBattle() {
        if (status != BattleStatus.WAITING) {
            return;
        }
        this.startTime = new Date();
        this.status = BattleStatus.IN_PROGRESS;
        addLog("??????????" + team1.getFamilyName() + " VS " + team2.getFamilyName());
    }

    public void simulateBattle() {
        if (status != BattleStatus.IN_PROGRESS) {
            return;
        }

        addLog("=== ?????? ===");
        
        int team1Power = calculatePower(team1);
        int team2Power = calculatePower(team2);

        addLog(team1.getFamilyName() + " ???: " + team1Power);
        addLog(team2.getFamilyName() + " ???: " + team2Power);

        Random random = new Random();
        int team1Roll = team1Power + random.nextInt(100);
        int team2Roll = team2Power + random.nextInt(100);

        addLog(team1.getFamilyName() + " ???: " + team1Roll);
        addLog(team2.getFamilyName() + " ???: " + team2Roll);

        if (team1Roll >= team2Roll) {
            winnerFamilyId = team1.getFamilyId();
            winnerFamilyName = team1.getFamilyName();
            addLog(team1.getFamilyName() + " ??????");
        } else {
            winnerFamilyId = team2.getFamilyId();
            winnerFamilyName = team2.getFamilyName();
            addLog(team2.getFamilyName() + " ??????");
        }

        endBattle();
    }

    private int calculatePower(BattleTeam team) {
        int basePower = team.getMemberCount() * 100;
        basePower += team.getSelectedHeroes().size() * 50;
        
        for (FamilyMember member : team.getMembers()) {
            basePower += member.getContribution() / 100;
        }
        
        return basePower;
    }

    private void endBattle() {
        this.endTime = new Date();
        this.status = BattleStatus.FINISHED;
        addLog("=== ??????? ===");
    }

    private void addLog(String message) {
        battleLog.add("[" + new Date().toString() + "] " + message);
    }

    public String getBattleId() {
        return battleId;
    }

    public void setBattleId(String battleId) {
        this.battleId = battleId;
    }

    public BattleTeam getTeam1() {
        return team1;
    }

    public void setTeam1(BattleTeam team1) {
        this.team1 = team1;
    }

    public BattleTeam getTeam2() {
        return team2;
    }

    public void setTeam2(BattleTeam team2) {
        this.team2 = team2;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getWinnerFamilyId() {
        return winnerFamilyId;
    }

    public void setWinnerFamilyId(String winnerFamilyId) {
        this.winnerFamilyId = winnerFamilyId;
    }

    public String getWinnerFamilyName() {
        return winnerFamilyName;
    }

    public void setWinnerFamilyName(String winnerFamilyName) {
        this.winnerFamilyName = winnerFamilyName;
    }

    public BattleStatus getStatus() {
        return status;
    }

    public void setStatus(BattleStatus status) {
        this.status = status;
    }

    public List<String> getBattleLog() {
        return battleLog;
    }

    public void setBattleLog(List<String> battleLog) {
        this.battleLog = battleLog;
    }
}

