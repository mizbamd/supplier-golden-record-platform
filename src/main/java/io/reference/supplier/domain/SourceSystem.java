package io.reference.supplier.domain;

public enum SourceSystem {
    MAINFRAME("mainframe", 1),
    SQL("sql", 2),
    DB2("db2", 3);

    private final String code;
    private final int survivorshipRank;

    SourceSystem(String code, int survivorshipRank) {
        this.code = code;
        this.survivorshipRank = survivorshipRank;
    }

    public String code() {
        return code;
    }

    public int survivorshipRank() {
        return survivorshipRank;
    }

    public static SourceSystem fromCode(String code) {
        for (SourceSystem system : values()) {
            if (system.code.equalsIgnoreCase(code)) {
                return system;
            }
        }
        throw new IllegalArgumentException("unknown source system: " + code);
    }
}
