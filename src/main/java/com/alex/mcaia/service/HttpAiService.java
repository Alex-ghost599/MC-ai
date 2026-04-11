package com.alex.mcaia.service;

import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.exception.AiServiceException;
import com.alex.mcaia.exception.ApiUnavailableException;
import com.alex.mcaia.exception.InvalidResponseException;
import com.alex.mcaia.model.ChatChoice;
import com.alex.mcaia.model.ChatRequest;
import com.alex.mcaia.model.ChatResponse;
import com.alex.mcaia.prompt.PromptBuilder;
import com.alex.mcaia.util.JsonUtils;

import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

public final class HttpAiService implements AiService {
    private final PromptBuilder promptBuilder;
    private final Supplier<RuntimeConfig> runtimeConfigSupplier;

    public HttpAiService(PromptBuilder promptBuilder, Supplier<RuntimeConfig> runtimeConfigSupplier) {
        this.promptBuilder = promptBuilder;
        this.runtimeConfigSupplier = runtimeConfigSupplier;
    }

    @Override
    public CompletableFuture<String> ask(String question, GameContext gameContext) {
        RuntimeConfig config = runtimeConfigSupplier.get();
        ChatRequest chatRequest = promptBuilder.buildRequest(config, question, gameContext);
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(URI.create(config.chatCompletionsUrl()))
                .timeout(Duration.ofMillis(config.requestTimeoutMs()))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.GSON.toJson(chatRequest), StandardCharsets.UTF_8));

        if (config.hasEffectiveApiKey()) {
            requestBuilder.header("Authorization", "Bearer " + config.effectiveApiKey());
        }

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.connectTimeoutMs()))
                .build();

        return httpClient.sendAsync(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .handle((response, throwable) -> {
                    if (throwable != null) {
                        throw new CompletionException(mapException(throwable));
                    }

                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        throw new CompletionException(new ApiUnavailableException("AI 服务返回 HTTP " + response.statusCode()));
                    }

                    try {
                        return extractContent(response.body());
                    } catch (AiServiceException exception) {
                        throw new CompletionException(exception);
                    }
                });
    }

    public static String extractContent(String responseBody) {
        ChatResponse chatResponse = JsonUtils.GSON.fromJson(responseBody, ChatResponse.class);
        if (chatResponse == null || chatResponse.choices() == null || chatResponse.choices().isEmpty()) {
            throw new InvalidResponseException("Missing choices in response.");
        }

        ChatChoice choice = chatResponse.choices().get(0);
        if (choice == null || choice.message() == null || choice.message().content() == null || choice.message().content().isBlank()) {
            throw new InvalidResponseException("Missing content in first choice.");
        }

        return choice.message().content().trim();
    }

    private static AiServiceException mapException(Throwable throwable) {
        Throwable cause = unwrap(throwable);
        if (cause instanceof AiServiceException aiServiceException) {
            return aiServiceException;
        }
        if (cause instanceof HttpTimeoutException) {
            return new ApiUnavailableException("AI 请求超时", cause);
        }
        if (cause instanceof ConnectException || cause instanceof UnknownHostException) {
            return new ApiUnavailableException("无法连接到 AI 服务", cause);
        }
        if (cause instanceof IllegalArgumentException) {
            return new AiServiceException("请求配置无效", cause);
        }
        return new AiServiceException("AI 请求失败", cause);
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
