package com.alex.mcaia.service;

public enum CapabilitySupport {
    SUPPORTED("支持"),
    PARTIAL("部分支持"),
    UNSUPPORTED("不支持"),
    UNKNOWN("未知");

    private final String displayName;

    CapabilitySupport(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
