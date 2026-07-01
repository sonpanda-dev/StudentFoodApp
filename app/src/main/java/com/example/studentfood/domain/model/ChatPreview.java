package com.example.studentfood.domain.model;

public class ChatPreview {
    private String userId;
    private String userName;
    private String userAvatar;
    private String lastMessage;
    private long lastMessageTimestamp;
    private int unreadCount;

    public ChatPreview() {
    }

    public ChatPreview(String userId, String userName, String userAvatar, String lastMessage, long lastMessageTimestamp, int unreadCount) {
        this.userId = userId;
        this.userName = userName;
        this.userAvatar = userAvatar;
        this.lastMessage = lastMessage;
        this.lastMessageTimestamp = lastMessageTimestamp;
        this.unreadCount = unreadCount;
    }

    public void setUserId(String userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public void setTimestamp(long lastMessageTimestamp) { this.lastMessageTimestamp = lastMessageTimestamp; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }

    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getUserAvatar() { return userAvatar; }
    public String getLastMessage() { return lastMessage; }
    public long getLastMessageTimestamp() { return lastMessageTimestamp; }
    public int getUnreadCount() { return unreadCount; }
}
