package oes.model;

/** Roles supported by the system. */
public enum Role {
    STUDENT("Student"),
    FACULTY("Faculty"),
    ADMIN("Admin");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /** Shown in the "Login As" combo box. */
    @Override
    public String toString() {
        return label;
    }
}
