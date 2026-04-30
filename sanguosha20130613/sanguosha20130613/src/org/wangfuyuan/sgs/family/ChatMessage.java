package org.wangfuyuan.sgs.family;

import java.util.Date;

public class ChatMessage {
    private String senderId;
    private String senderName;
    private String content;
    private Date sendTime;
    private boolean isSystemMessage;

    public ChatMessage(String senderId, String senderName, String content) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.content = content;
        this.sendTime = new Date();
        this.isSystemMessage = false;
    }

    public ChatMessage(String senderName, String content, boolean isSystem) {
        this.senderId = "system";
        this.senderName = senderName;
        this.content = content;
        this.sendTime = new Date();
        this.isSystemMessage = isSystem;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public boolean isSystemMessage() {
        return isSystemMessage;
    }

    public void setSystemMessage(boolean systemMessage) {
        isSystemMessage = systemMessage;
    }

    public String toString() {
        String timeStr = String.format("%tH:%tM", sendTime, sendTime);
        if (isSystemMessage) {
            return "[" + timeStr + "] [\u7cfb\u7edf] " + content;
        } else {
            return "[" + timeStr + "] " + senderName + ": " + content;
        }
    }
}
