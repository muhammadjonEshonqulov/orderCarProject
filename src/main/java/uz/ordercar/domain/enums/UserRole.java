// User Role Enum
package uz.ordercar.domain.enums;

public enum UserRole {
    ADMIN("Admin"),
    OPERATOR("Operator"),
    MANAGER("Menejer");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

