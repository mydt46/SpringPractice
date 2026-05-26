package mydao.SpringPractice.system.common;

import lombok.Getter;

@Getter
public enum RoleType {
    USER("USER", "User"),
    TEMP_USER("TEMP_USER", "Temporary User"),
    MANAGER("MANAGER", "Administrator"),
    ADMIN("ADMIN", "Admin");
    private final String name;
    private final String description;

    RoleType(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
