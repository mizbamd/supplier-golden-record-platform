package io.reference.supplier.domain;

public enum RelationshipType {
    ONE_P("1P"),
    DSV("DSV"),
    THREE_P("3P");

    private final String code;

    RelationshipType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public static RelationshipType fromCode(String code) {
        for (RelationshipType type : values()) {
            if (type.code.equalsIgnoreCase(code) || type.name().equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("unknown relationship type: " + code);
    }
}
