package org.wangfuyuan.sgs.family;

import java.util.ArrayList;
import java.util.List;

public class FamilyChatRoom {
    private String familyId;
    private List<ChatMessage> messages;
    private int maxMessages;

    public FamilyChatRoom(String familyId) {
        this.familyId = familyId;
        this.messages = new ArrayList<ChatMessage>();
        this.maxMessages = 100;
    }

    public void addMessage(String senderId, String senderName, String content) {
        ChatMessage msg = new ChatMessage(senderId, senderName, content);
        addMessage(msg);
    }

    public void addMessage(String senderName, String content) {
        ChatMessage msg = new ChatMessage(senderName, content, true);
        addMessage(msg);
    }

    private void addMessage(ChatMessage msg) {
        messages.add(msg);
        if (messages.size() > maxMessages) {
            messages.remove(0);
        }
    }

    public List<ChatMessage> getMessages() {
        return new ArrayList<ChatMessage>(messages);
    }

    public List<ChatMessage> getRecentMessages(int count) {
        if (messages.size() <= count) {
            return new ArrayList<ChatMessage>(messages);
        }
        return new ArrayList<ChatMessage>(messages.subList(messages.size() - count, messages.size()));
    }

    public void clearMessages() {
        messages.clear();
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public int getMaxMessages() {
        return maxMessages;
    }

    public void setMaxMessages(int maxMessages) {
        this.maxMessages = maxMessages;
    }
}
