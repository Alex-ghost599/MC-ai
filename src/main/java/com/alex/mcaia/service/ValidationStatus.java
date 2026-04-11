package com.alex.mcaia.service;

public enum ValidationStatus {
    NOT_VALIDATED("未验证"),
    VALIDATING("验证中"),
    PASSED("通过"),
    WARNING("警告"),
    FAILED("失败");

    private final String displayName;

    ValidationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isSuccessful() {
        return this == PASSED || this == WARNING;
    }
}
