package com.campus.defissportifs.model;


public enum Role {
    STUDENT("STUDENT", "Étudiant"),
    ORGANIZER("ORGANIZER", "Organisateur"),
    MANAGER("MANAGER", "Gestionnaire de résultats"),
    ADMIN("ADMIN", "Responsable");

    private final String code;
    private final String label;

    Role(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static Role fromCode(String code) {
        if (code == null) {
            return STUDENT;
        }
        for (Role role : values()) {
            if (role.code.equalsIgnoreCase(code.trim()) || role.label.equalsIgnoreCase(code.trim())) {
                return role;
            }
        }
        return STUDENT;
    }
}
