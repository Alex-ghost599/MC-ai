package com.alex.mcaia.service;

public record ConfigValidationResult(
        ValidationStatus status,
        String summary,
        String connectivityMessage,
        String modelMessage,
        String toolMessage,
        CapabilitySupport toolCapability
) {
    public static ConfigValidationResult notValidated() {
        return new ConfigValidationResult(
                ValidationStatus.NOT_VALIDATED,
                "尚未验证当前配置。",
                "未执行",
                "未执行",
                "未执行",
                CapabilitySupport.UNKNOWN
        );
    }

    public static ConfigValidationResult validating() {
        return new ConfigValidationResult(
                ValidationStatus.VALIDATING,
                "正在验证配置，请稍候。",
                "验证中",
                "等待中",
                "等待中",
                CapabilitySupport.UNKNOWN
        );
    }

    public static ConfigValidationResult failed(String summary) {
        return new ConfigValidationResult(
                ValidationStatus.FAILED,
                summary,
                summary,
                "未执行",
                "未执行",
                CapabilitySupport.UNKNOWN
        );
    }
}
