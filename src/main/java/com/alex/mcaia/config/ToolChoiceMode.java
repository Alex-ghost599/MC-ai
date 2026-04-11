package com.alex.mcaia.config;

public enum ToolChoiceMode {
    OFF("关闭"),
    AUTO("自动"),
    REQUIRED("强制");

    private final String displayName;

    ToolChoiceMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static ToolChoiceMode fromStoredValue(String value) {
        if (value == null || value.isBlank()) {
            return OFF;
        }

        for (ToolChoiceMode mode : values()) {
            if (mode.name().equalsIgnoreCase(value.trim())) {
                return mode;
            }
        }
        return OFF;
    }
}
