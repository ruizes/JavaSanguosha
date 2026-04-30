package org.wangfuyuan.sgs.family;

import java.util.ArrayList;
import java.util.List;

public class BattleTeam {
    private String teamId;
    private String familyId;
    private String familyName;
    private List<FamilyMember> members;
    private List<String> selectedHeroes;
    private boolean ready;

    public BattleTeam(String familyId, String familyName) {
        this.familyId = familyId;
        this.familyName = familyName;
        this.teamId = "team_" + familyId + "_" + System.currentTimeMillis();
        this.members = new ArrayList<FamilyMember>();
        this.selectedHeroes = new ArrayList<String>();
        this.ready = false;
    }

    public boolean addMember(FamilyMember member) {
        if (members.size() >= 3) {
            return false;
        }
        for (FamilyMember m : members) {
            if (m.getPlayerId().equals(member.getPlayerId())) {
                return false;
            }
        }
        members.add(member);
        return true;
    }

    public boolean removeMember(String playerId) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getPlayerId().equals(playerId)) {
                members.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean selectHero(String heroId) {
        if (selectedHeroes.contains(heroId)) {
            return false;
        }
        if (selectedHeroes.size() >= 3) {
            return false;
        }
        selectedHeroes.add(heroId);
        return true;
    }

    public boolean canBattle() {
        return members.size() >= 1 && selectedHeroes.size() >= 1;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getFamilyName() {
        return familyName;
    }

    public void setFamilyName(String familyName) {
        this.familyName = familyName;
    }

    public List<FamilyMember> getMembers() {
        return members;
    }

    public void setMembers(List<FamilyMember> members) {
        this.members = members;
    }

    public List<String> getSelectedHeroes() {
        return selectedHeroes;
    }

    public void setSelectedHeroes(List<String> selectedHeroes) {
        this.selectedHeroes = selectedHeroes;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public int getMemberCount() {
        return members.size();
    }
}
