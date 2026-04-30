package org.wangfuyuan.sgs.family;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FamilyManagement {
    private static FamilyManagement instance;
    private Map<String, Family> families;
    private Map<String, String> playerFamilyMap;
    private List<FamilyBattle> battleHistory;

    private FamilyManagement() {
        families = new HashMap<String, Family>();
        playerFamilyMap = new HashMap<String, String>();
        battleHistory = new ArrayList<FamilyBattle>();
    }

    public static FamilyManagement getInstance() {
        if (instance == null) {
            instance = new FamilyManagement();
        }
        return instance;
    }

    public static void reset() {
        instance = new FamilyManagement();
    }

    public Family createFamily(String familyName, String creatorId, String creatorName) {
        if (playerFamilyMap.containsKey(creatorId)) {
            return null;
        }
        for (Family family : families.values()) {
            if (family.getFamilyName().equals(familyName)) {
                return null;
            }
        }
        String familyId = "family_" + System.currentTimeMillis();
        Family newFamily = new Family(familyId, familyName, creatorId, creatorName);
        families.put(familyId, newFamily);
        playerFamilyMap.put(creatorId, familyId);
        return newFamily;
    }

    public boolean joinFamily(String familyId, String playerId, String playerName) {
        if (playerFamilyMap.containsKey(playerId)) {
            return false;
        }
        Family family = families.get(familyId);
        if (family == null) {
            return false;
        }
        boolean success = family.addMember(playerId, playerName);
        if (success) {
            playerFamilyMap.put(playerId, familyId);
        }
        return success;
    }

    public boolean leaveFamily(String playerId) {
        String familyId = playerFamilyMap.get(playerId);
        if (familyId == null) {
            return false;
        }
        Family family = families.get(familyId);
        if (family == null) {
            playerFamilyMap.remove(playerId);
            return true;
        }
        FamilyMember member = family.getMember(playerId);
        if (member != null && member.isLeader()) {
            return false;
        }
        boolean success = family.removeMember(playerId);
        if (success) {
            playerFamilyMap.remove(playerId);
        }
        return success;
    }

    public boolean disbandFamily(String playerId) {
        String familyId = playerFamilyMap.get(playerId);
        if (familyId == null) {
            return false;
        }
        Family family = families.get(familyId);
        if (family == null) {
            return false;
        }
        FamilyMember member = family.getMember(playerId);
        if (member == null || !member.isLeader()) {
            return false;
        }
        for (FamilyMember m : family.getMembers()) {
            playerFamilyMap.remove(m.getPlayerId());
        }
        families.remove(familyId);
        return true;
    }

    public Family getFamilyByPlayer(String playerId) {
        String familyId = playerFamilyMap.get(playerId);
        if (familyId == null) {
            return null;
        }
        return families.get(familyId);
    }

    public Family getFamilyById(String familyId) {
        return families.get(familyId);
    }

    public List<Family> getAllFamilies() {
        return new ArrayList<Family>(families.values());
    }

    public boolean setMemberRole(String operatorId, String targetPlayerId, FamilyRole newRole) {
        String familyId = playerFamilyMap.get(operatorId);
        if (familyId == null) {
            return false;
        }
        Family family = families.get(familyId);
        if (family == null) {
            return false;
        }
        FamilyMember operator = family.getMember(operatorId);
        if (operator == null || !operator.canManageFamily()) {
            return false;
        }
        if (!operator.isLeader() && newRole == FamilyRole.LEADER) {
            return false;
        }
        return family.setMemberRole(targetPlayerId, newRole);
    }

    public FamilyBattle startFamilyBattle(String familyId1, String familyId2) {
        Family family1 = families.get(familyId1);
        Family family2 = families.get(familyId2);
        if (family1 == null || family2 == null) {
            return null;
        }
        BattleTeam team1 = new BattleTeam(family1.getFamilyId(), family1.getFamilyName());
        BattleTeam team2 = new BattleTeam(family2.getFamilyId(), family2.getFamilyName());
        for (FamilyMember member : family1.getOnlineMembers()) {
            team1.addMember(member);
        }
        for (FamilyMember member : family2.getOnlineMembers()) {
            team2.addMember(member);
        }
        for (String heroId : family1.getSharedHeroes()) {
            team1.selectHero(heroId);
        }
        for (String heroId : family2.getSharedHeroes()) {
            team2.selectHero(heroId);
        }
        FamilyBattle battle = new FamilyBattle(team1, team2);
        battle.startBattle();
        battle.simulateBattle();
        if (battle.getWinnerFamilyId() != null) {
            if (battle.getWinnerFamilyId().equals(familyId1)) {
                family1.recordBattleResult(true);
                family2.recordBattleResult(false);
            } else {
                family1.recordBattleResult(false);
                family2.recordBattleResult(true);
            }
        }
        battleHistory.add(battle);
        return battle;
    }

    public void setPlayerOnline(String playerId, boolean online) {
        Family family = getFamilyByPlayer(playerId);
        if (family != null) {
            FamilyMember member = family.getMember(playerId);
            if (member != null) {
                member.setOnline(online);
            }
        }
    }

    public List<FamilyBattle> getBattleHistory() {
        return new ArrayList<FamilyBattle>(battleHistory);
    }

    public int getFamilyCount() {
        return families.size();
    }
}
