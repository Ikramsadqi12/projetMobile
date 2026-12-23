package com.campus.defissportifs.model;


public class User {
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SUSPENDED = "SUSPENDED";

    private long id;
    private String lastName;
    private String firstName;
    private String email;
    private String passwordHash;
    private String institution;
    private String major;
    private Role role;
    private String status;
    private long createdAt;

    public User() {
        this.role = Role.STUDENT;
        this.status = STATUS_ACTIVE;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getFullName() {
        String f = firstName == null ? "" : firstName.trim();
        String l = lastName == null ? "" : lastName.trim();
        return (f + " " + l).trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role == null ? Role.STUDENT : role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isSuspended() {
        return STATUS_SUSPENDED.equalsIgnoreCase(status);
    }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
