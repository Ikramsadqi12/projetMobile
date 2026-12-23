package com.campus.defissportifs.model;


public class Participation {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_FINISHED = "FINISHED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private long id;
    private long challengeId;
    private long userId;
    private String status;
    private long joinedAt;

    // Champs joints pour affichage
    private String studentName;
    private String studentEmail;
    private String studentInstitution;
    private String studentMajor;
    private String challengeTitle;
    private String challengeSport;
    private String challengeEndDate;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getChallengeId() { return challengeId; }
    public void setChallengeId(long challengeId) { this.challengeId = challengeId; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentInstitution() { return studentInstitution; }
    public void setStudentInstitution(String studentInstitution) { this.studentInstitution = studentInstitution; }

    public String getStudentMajor() { return studentMajor; }
    public void setStudentMajor(String studentMajor) { this.studentMajor = studentMajor; }

    public String getChallengeTitle() { return challengeTitle; }
    public void setChallengeTitle(String challengeTitle) { this.challengeTitle = challengeTitle; }

    public String getChallengeSport() { return challengeSport; }
    public void setChallengeSport(String challengeSport) { this.challengeSport = challengeSport; }

    public String getChallengeEndDate() { return challengeEndDate; }
    public void setChallengeEndDate(String challengeEndDate) { this.challengeEndDate = challengeEndDate; }

    public String getStatusLabel() {
        return getLabelForStatus(status);
    }

    public static String getLabelForStatus(String status) {
        if (STATUS_PENDING.equals(status)) return "En attente";
        if (STATUS_CONFIRMED.equals(status)) return "Confirmée";
        if (STATUS_FINISHED.equals(status)) return "Terminée";
        if (STATUS_CANCELLED.equals(status)) return "Annulée";
        return "Non inscrit";
    }
}
