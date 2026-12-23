package com.campus.defissportifs.model;


public class NotificationItem {
    public static final String TYPE_JOIN = "JOIN";
    public static final String TYPE_CHALLENGE_UPDATE = "CHALLENGE_UPDATE";
    public static final String TYPE_RESULT_VALIDATED = "RESULT_VALIDATED";
    public static final String TYPE_RESULT_REJECTED = "RESULT_REJECTED";
    public static final String TYPE_CHALLENGE_ENDED = "CHALLENGE_ENDED";
    public static final String TYPE_RANKING_PUBLISHED = "RANKING_PUBLISHED";

    private long id;
    private long userId;
    private long challengeId;
    private String title;
    private String message;
    private String type;
    private boolean read;
    private long createdAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getChallengeId() { return challengeId; }
    public void setChallengeId(long challengeId) { this.challengeId = challengeId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
