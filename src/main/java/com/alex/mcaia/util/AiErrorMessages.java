package com.alex.mcaia.util;

import com.alex.mcaia.exception.AiServiceException;
import com.alex.mcaia.exception.ApiUnavailableException;
import com.alex.mcaia.exception.InvalidResponseException;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public final class AiErrorMessages {
    private AiErrorMessages() {
    }

    public static String toUserMessage(Throwable throwable) {
        Throwable cause = unwrap(throwable);
        if (cause instanceof InvalidResponseException) {
            return "收到的响应格式异常，请检查兼容接口。";
        }
        if (cause instanceof ApiUnavailableException apiUnavailableException) {
            Throwable rootCause = unwrap(apiUnavailableException);
            if (rootCause instanceof HttpTimeoutException || apiUnavailableException.getMessage().contains("超时")) {
                return "请求超时，请稍后重试或换小一点的模型。";
            }
            if (rootCause instanceof ConnectException || rootCause instanceof UnknownHostException || apiUnavailableException.getMessage().contains("无法连接")) {
                return "无法连接到 AI 服务，请确认后端地址可访问。";
            }
            return "AI 服务暂时不可用，请稍后重试。";
        }
        if (cause instanceof AiServiceException) {
            return "AI 请求失败，请查看日志。";
        }
        return "发生未知错误，请查看日志。";
    }

    private static Throwable unwrap(Throwable throwable) {
        Throwable current = throwable;
        while (current instanceof CompletionException || current instanceof ExecutionException) {
            if (current.getCause() == null) {
                break;
            }
            current = current.getCause();
        }
        return current;
    }
}
