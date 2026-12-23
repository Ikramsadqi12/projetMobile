package com.campus.defissportifs.model;


public class RankingEntry {
    private int rank;
    private long userId;
    private String fullName;
    private String institution;
    private String major;
    private double scoreOrPoints;
    private String unit;
    private int validatedChallengesCount;

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public double getScoreOrPoints() { return scoreOrPoints; }
    public void setScoreOrPoints(double scoreOrPoints) { this.scoreOrPoints = scoreOrPoints; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public int getValidatedChallengesCount() { return validatedChallengesCount; }
    public void setValidatedChallengesCount(int validatedChallengesCount) {
        this.validatedChallengesCount = validatedChallengesCount;
    }
}
