package com.campus.defissportifs.model;


public class Challenge {
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_FINISHED = "FINISHED";

    public static final String RULE_HIGHEST_WINS = "HIGHEST_WINS";
    public static final String RULE_LOWEST_WINS = "LOWEST_WINS";

    private long id;
    private long organizerId;
    private String organizerName;
    private String title;
    private String description;
    private String sport;
    private String objectiveLabel;
    private String objectiveUnit;
    private String rankingRule;
    private String startDate;
    private String endDate;
    private String location;
    private int maxParticipants;
    private int currentParticipants;
    private String rules;
    private String status;
    private boolean moderatedHidden;
    private long createdAt;

    public Challenge() {
        this.rankingRule = RULE_HIGHEST_WINS;
        this.status = STATUS_DRAFT;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOrganizerId() { return organizerId; }
    public void setOrganizerId(long organizerId) { this.organizerId = organizerId; }

    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getObjectiveLabel() { return objectiveLabel; }
    public void setObjectiveLabel(String objectiveLabel) { this.objectiveLabel = objectiveLabel; }

    public String getObjectiveUnit() { return objectiveUnit; }
    public void setObjectiveUnit(String objectiveUnit) { this.objectiveUnit = objectiveUnit; }

    public String getRankingRule() { return rankingRule; }
    public void setRankingRule(String rankingRule) { this.rankingRule = rankingRule; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public int getCurrentParticipants() { return currentParticipants; }
    public void setCurrentParticipants(int currentParticipants) { this.currentParticipants = currentParticipants; }

    public int getRemainingPlaces() {
        return Math.max(0, maxParticipants - currentParticipants);
    }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isModeratedHidden() { return moderatedHidden; }
    public void setModeratedHidden(boolean moderatedHidden) { this.moderatedHidden = moderatedHidden; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getStatusLabel() {
        if (STATUS_PUBLISHED.equals(status)) return "Publié";
        if (STATUS_DRAFT.equals(status)) return "Brouillon";
        if (STATUS_CANCELLED.equals(status)) return "Annulé";
        if (STATUS_FINISHED.equals(status)) return "Terminé";
        return status;
    }

    public String getRankingRuleLabel() {
        return RULE_LOWEST_WINS.equals(rankingRule)
                ? "Temps / Score le plus bas gagne"
                : "Score le plus élevé gagne";
    }
}
