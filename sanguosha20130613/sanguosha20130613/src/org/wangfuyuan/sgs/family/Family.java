package org.wangfuyuan.sgs.family;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Family {
    private String familyId;
    private String familyName;
    private String description;
    private Date createTime;
    private int level;
    private int exp;
    private int maxMembers;
    private List<FamilyMember> members;
    private List<String> sharedHeroes;
    private FamilyChatRoom chatRoom;
    private int battleWinCount;
    private int battleLoseCount;

    public Family(String familyId, String familyName, String creatorId, String creatorName) {
        this.familyId = familyId;
        this.familyName = familyName;
        this.description = "???????" + familyName + "??";
        this.createTime = new Date();
        this.level = 1;
        this.exp = 0;
        this.maxMembers = 20;
        this.members = new ArrayList<FamilyMember>();
        this.sharedHeroes = new ArrayList<String>();
        this.chatRoom = new FamilyChatRoom(familyId);
        this.battleWinCount = 0;
        this.battleLoseCount = 0;

        FamilyMember creator = new FamilyMember(creatorId, creatorName, FamilyRole.LEADER);
        this.members.add(creator);
    }

    public boolean addMember(String playerId, String playerName) {
        if (members.size() >= maxMembers) {
            return false;
        }
        for (FamilyMember member : members) {
            if (member.getPlayerId().equals(playerId)) {
                return false;
            }
        }
        FamilyMember newMember = new FamilyMember(playerId, playerName, FamilyRole.MEMBER);
        members.add(newMember);
        chatRoom.addMessage("??", playerName + "????????‰Ç");
        return true;
    }

    public boolean removeMember(String playerId) {
        for (int i = 0; i < members.size(); i++) {
            FamilyMember member = members.get(i);
            if (member.getPlayerId().equals(playerId)) {
                if (member.isLeader()) {
                    return false;
                }
                chatRoom.addMessage("??", member.getPlayerName() + "???????");
                members.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean setMemberRole(String playerId, FamilyRole newRole) {
        for (FamilyMember member : members) {
            if (member.getPlayerId().equals(playerId)) {
                member.setRole(newRole);
                chatRoom.addMessage("??", member.getPlayerName() + "???¦Ë??????" + newRole.getName());
                return true;
            }
        }
        return false;
    }

    public FamilyMember getMember(String playerId) {
        for (FamilyMember member : members) {
            if (member.getPlayerId().equals(playerId)) {
                return member;
            }
        }
        return null;
    }

    public FamilyMember getLeader() {
        for (FamilyMember member : members) {
            if (member.isLeader()) {
                return member;
            }
        }
        return null;
    }

    public List<FamilyMember> getOnlineMembers() {
        List<FamilyMember> onlineList = new ArrayList<FamilyMember>();
        for (FamilyMember member : members) {
            if (member.isOnline()) {
                onlineList.add(member);
            }
        }
        return onlineList;
    }

    public void addSharedHero(String heroId) {
        if (!sharedHeroes.contains(heroId)) {
            sharedHeroes.add(heroId);
        }
    }

    public void removeSharedHero(String heroId) {
        sharedHeroes.remove(heroId);
    }

    public void addExp(int amount) {
        this.exp += amount;
        checkLevelUp();
    }

    private void checkLevelUp() {
        int expNeeded = level * 1000;
        if (exp >= expNeeded) {
            level++;
            exp -= expNeeded;
            maxMembers += 5;
            chatRoom.addMessage("??", "??????????" + level + "????????????????" + maxMembers + "??");
        }
    }

    public void recordBattleResult(boolean win) {
        if (win) {
            battleWinCount++;
            addExp(500);
        } else {
            battleLoseCount++;
            addExp(100);
        }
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public int getMaxMembers() {
        return maxMembers;
    }

    public void setMaxMembers(int maxMembers) {
        this.maxMembers = maxMembers;
    }

    public List<FamilyMember> getMembers() {
        return members;
    }

    public void setMembers(List<FamilyMember> members) {
        this.members = members;
    }

    public List<String> getSharedHeroes() {
        return sharedHeroes;
    }

    public void setSharedHeroes(List<String> sharedHeroes) {
        this.sharedHeroes = sharedHeroes;
    }

    public FamilyChatRoom getChatRoom() {
        return chatRoom;
    }

    public void setChatRoom(FamilyChatRoom chatRoom) {
        this.chatRoom = chatRoom;
    }

    public int getBattleWinCount() {
        return battleWinCount;
    }

    public void setBattleWinCount(int battleWinCount) {
        this.battleWinCount = battleWinCount;
    }

    public int getBattleLoseCount() {
        return battleLoseCount;
    }

    public void setBattleLoseCount(int battleLoseCount) {
        this.battleLoseCount = battleLoseCount;
    }

    public int getMemberCount() {
        return members.size();
    }
}

