package org.example.iam_service.model;

public enum Role {
    CITIZEN("CITIZEN"),
    WORKER("WORKER"),
    JUNIOR_ENGINEER("JUNIOR_ENGINEER"),
    WARD_MEMBER("WARD_MEMBER"),
    COLLECTOR("COLLECTOR");

    private final String value;

    // Constructor (must be private or package-private)
    Role(String value) {
        this.value = value;
    }

    // Getter to retrieve the string value
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}