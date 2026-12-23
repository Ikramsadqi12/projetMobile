package com.campus.defissportifs.model;


public class ResultSubmission {
    public static final String REVIEW_PENDING = "PENDING";
    public static final String REVIEW_VALIDATED = "VALIDATED";
    public static final String REVIEW_REJECTED = "REJECTED";

    private long id;
    private long challengeId;
    private long studentId;
    private double submittedScore;
    private String proofLink;
    private String proofImageUri;
    private String comment;
    private String reviewStatus;
    private String rejectionReason;
    private Double validatedScore;
    private Long reviewerId;
    private long submittedAt;
    private Long validatedAt;

    // Champs joints pour affichage
    private String studentName;
    private String studentInstitution;
    private String challengeTitle;
    private String challengeUnit;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getChallengeId() { return challengeId; }
    public void setChallengeId(long challengeId) { this.challengeId = challengeId; }

    public long getStudentId() { return studentId; }
    public void setStudentId(long studentId) { this.studentId = studentId; }

    public double getSubmittedScore() { return submittedScore; }
    public void setSubmittedScore(double submittedScore) { this.submittedScore = submittedScore; }

    public String getProofLink() { return proofLink; }
    public void setProofLink(String proofLink) { this.proofLink = proofLink; }

    public String getProofImageUri() { return proofImageUri; }
    public void setProofImageUri(String proofImageUri) { this.proofImageUri = proofImageUri; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Double getValidatedScore() { return validatedScore; }
    public void setValidatedScore(Double validatedScore) { this.validatedScore = validatedScore; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public long getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(long submittedAt) { this.submittedAt = submittedAt; }

    public Long getValidatedAt() { return validatedAt; }
    public void setValidatedAt(Long validatedAt) { this.validatedAt = validatedAt; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentInstitution() { return studentInstitution; }
    public void setStudentInstitution(String studentInstitution) { this.studentInstitution = studentInstitution; }

    public String getChallengeTitle() { return challengeTitle; }
    public void setChallengeTitle(String challengeTitle) { this.challengeTitle = challengeTitle; }

    public String getChallengeUnit() { return challengeUnit; }
    public void setChallengeUnit(String challengeUnit) { this.challengeUnit = challengeUnit; }

    public String getReviewStatusLabel() {
        if (REVIEW_PENDING.equals(reviewStatus)) return "En attente";
        if (REVIEW_VALIDATED.equals(reviewStatus)) return "Validé";
        if (REVIEW_REJECTED.equals(reviewStatus)) return "Rejeté";
        return reviewStatus;
    }
}
