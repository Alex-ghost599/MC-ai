package com.alex.mcaia.service;

import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.util.JsonUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public final class ConfigValidationService {
    private static final String TOOL_PROBE_NAME = "probe_capability";

    public CompletableFuture<ConfigValidationResult> validate(RuntimeConfig config) {
        return CompletableFuture.supplyAsync(() -> validateBlocking(config));
    }

    ConfigValidationResult validateBlocking(RuntimeConfig config) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.connectTimeoutMs()))
                .build();

        ModelProbeResult modelProbeResult = probeModels(client, config);
        if (modelProbeResult.authFailed()) {
            return new ConfigValidationResult(
                    ValidationStatus.FAILED,
                    "鉴权失败或接口不可用。",
                    modelProbeResult.connectivityMessage(),
                    modelProbeResult.modelMessage(),
                    "未执行",
                    CapabilitySupport.UNKNOWN
            );
        }

        ProbeHttpResult completionProbe = probeCompletion(client, config);
        if (!completionProbe.success()) {
            return new ConfigValidationResult(
                    ValidationStatus.FAILED,
                    "普通 completion 探测失败。",
                    modelProbeResult.connectivityMessage(),
                    completionProbe.message(),
                    "未执行",
                    CapabilitySupport.UNKNOWN
            );
        }

        ToolProbeResult toolProbeResult = probeTools(client, config);
        ValidationStatus status = ValidationStatus.PASSED;
        String summary = "配置验证通过。";

        if (!modelProbeResult.modelFound()) {
            status = ValidationStatus.WARNING;
            summary = "连接可用，但模型列表无法确认或当前模型未出现在列表中。";
        }

        if (toolProbeResult.capabilitySupport() != CapabilitySupport.SUPPORTED) {
            status = ValidationStatus.WARNING;
            if (toolProbeResult.capabilitySupport() == CapabilitySupport.PARTIAL) {
                summary = "基础调用通过，tools 可用，但当前模型或接口不支持强制 tool_choice。";
            } else if (toolProbeResult.capabilitySupport() == CapabilitySupport.UNSUPPORTED) {
                summary = "基础调用通过，但当前模型或接口不支持 tools。";
            } else {
                summary = "基础调用通过，但无法确认 tools 能力。";
            }
        }

        return new ConfigValidationResult(
                status,
                summary,
                modelProbeResult.connectivityMessage(),
                modelProbeResult.modelMessage(),
                toolProbeResult.message(),
                toolProbeResult.capabilitySupport()
        );
    }

    private ModelProbeResult probeModels(HttpClient client, RuntimeConfig config) {
        HttpRequest request = newRequestBuilder(config, config.modelsUrl()).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                return new ModelProbeResult(false, true, "连接成功，但鉴权失败（HTTP " + response.statusCode() + "）。", "模型列表读取失败：鉴权失败。");
            }
            if (response.statusCode() == 404 || response.statusCode() == 405) {
                return new ModelProbeResult(false, false, "连接成功。", "提供商未提供标准 /models 接口，降级为 warning。");
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return new ModelProbeResult(false, true, "连接失败（HTTP " + response.statusCode() + "）。", "模型列表读取失败。");
            }

            List<String> modelIds = parseModelIds(response.body());
            if (modelIds.isEmpty()) {
                return new ModelProbeResult(false, false, "连接成功。", "模型列表返回为空或结构非标准，降级为 warning。");
            }

            boolean modelFound = modelIds.stream().anyMatch(model -> model.equals(config.model()));
            String modelMessage = modelFound
                    ? "模型列表读取成功，已找到模型 " + config.model() + "。"
                    : "模型列表读取成功，但未找到模型 " + config.model() + "。";
            return new ModelProbeResult(modelFound, false, "连接成功。", modelMessage);
        } catch (IOException exception) {
            return new ModelProbeResult(false, isAuthFailure(exception), userFriendlyNetworkMessage(exception), "模型列表读取失败。");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new CompletionException(exception);
        }
    }

    private ProbeHttpResult probeCompletion(HttpClient client, RuntimeConfig config) {
        JsonObject payload = buildCompletionPayload(config);
        HttpRequest request = newRequestBuilder(config, config.chatCompletionsUrl())
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.GSON.toJson(payload), StandardCharsets.UTF_8))
                .build();
        return executeProbe(client, request, body -> {
            JsonObject json = parseJson(body);
            JsonArray choices = json != null && json.has("choices") ? json.getAsJsonArray("choices") : null;
            if (choices == null || choices.isEmpty()) {
                return ProbeHttpResult.failure("completion 返回结构不合法。");
            }
            return ProbeHttpResult.success("普通 completion 探测成功。");
        });
    }

    private ToolProbeResult probeTools(HttpClient client, RuntimeConfig config) {
        JsonObject payload = buildToolProbePayload(config, false);
        HttpRequest request = newRequestBuilder(config, config.chatCompletionsUrl())
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.GSON.toJson(payload), StandardCharsets.UTF_8))
                .build();

        ProbeHttpResult autoResult = executeProbe(client, request, body -> {
            JsonObject json = parseJson(body);
            if (json == null) {
                return ProbeHttpResult.failure("tool 探测返回非 JSON。");
            }

            JsonArray choices = json.has("choices") ? json.getAsJsonArray("choices") : null;
            if (choices == null || choices.isEmpty()) {
                return ProbeHttpResult.failure("tool 探测返回缺少 choices。");
            }

            JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            if (message != null && message.has("tool_calls") && message.get("tool_calls").isJsonArray() && !message.getAsJsonArray("tool_calls").isEmpty()) {
                return ProbeHttpResult.success("tool 探测成功，模型返回了 tool_calls。");
            }

            return ProbeHttpResult.warning("接口接受了 tools 请求，但未返回 tool_calls。");
        });

        if (!autoResult.success()) {
            if (looksLikeUnsupportedToolsError(autoResult.message())) {
                return new ToolProbeResult(CapabilitySupport.UNSUPPORTED, autoResult.message());
            }
            if (autoResult.warning()) {
                return new ToolProbeResult(CapabilitySupport.UNKNOWN, autoResult.message());
            }
            return new ToolProbeResult(CapabilitySupport.UNKNOWN, autoResult.message());
        }

        JsonObject forcedPayload = buildToolProbePayload(config, true);
        HttpRequest forcedRequest = newRequestBuilder(config, config.chatCompletionsUrl())
                .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.GSON.toJson(forcedPayload), StandardCharsets.UTF_8))
                .build();
        ProbeHttpResult forcedResult = executeProbe(client, forcedRequest, body -> {
            JsonObject json = parseJson(body);
            if (json == null) {
                return ProbeHttpResult.failure("强制 tool_choice 探测返回非 JSON。");
            }

            JsonArray choices = json.has("choices") ? json.getAsJsonArray("choices") : null;
            if (choices == null || choices.isEmpty()) {
                return ProbeHttpResult.failure("强制 tool_choice 探测返回缺少 choices。");
            }

            JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            if (message != null && message.has("tool_calls") && message.get("tool_calls").isJsonArray() && !message.getAsJsonArray("tool_calls").isEmpty()) {
                return ProbeHttpResult.success("tool 探测成功，模型支持 tools 且支持强制 tool_choice。");
            }

            return ProbeHttpResult.warning("tools 探测成功，但强制 tool_choice 未返回 tool_calls。");
        });

        if (forcedResult.success()) {
            return new ToolProbeResult(CapabilitySupport.SUPPORTED, forcedResult.message());
        }
        if (looksLikeForcedToolChoiceUnsupportedError(forcedResult.message())) {
            return new ToolProbeResult(CapabilitySupport.PARTIAL, "tools 探测成功，但当前模型或接口不支持强制 tool_choice。");
        }
        if (looksLikeUnsupportedToolsError(forcedResult.message())) {
            return new ToolProbeResult(CapabilitySupport.UNSUPPORTED, forcedResult.message());
        }
        return new ToolProbeResult(CapabilitySupport.UNKNOWN, forcedResult.message());
    }

    private ProbeHttpResult executeProbe(HttpClient client, HttpRequest request, ProbeResponseInterpreter interpreter) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                return ProbeHttpResult.failure("鉴权失败（HTTP " + response.statusCode() + "）。");
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return ProbeHttpResult.failure("请求失败（HTTP " + response.statusCode() + "）： " + trimBody(response.body()));
            }
            return interpreter.interpret(response.body());
        } catch (IOException exception) {
            return ProbeHttpResult.failure(userFriendlyNetworkMessage(exception));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new CompletionException(exception);
        }
    }

    private HttpRequest.Builder newRequestBuilder(RuntimeConfig config, String url) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofMillis(config.requestTimeoutMs()))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json");
        if (config.hasEffectiveApiKey()) {
            builder.header("Authorization", "Bearer " + config.effectiveApiKey());
        }
        return builder;
    }

    private static JsonObject buildCompletionPayload(RuntimeConfig config) {
        JsonObject payload = new JsonObject();
        payload.addProperty("model", config.model());
        payload.addProperty("temperature", config.temperature());
        payload.addProperty("max_tokens", 16);
        payload.addProperty("top_p", config.topP());
        payload.addProperty("presence_penalty", config.presencePenalty());
        payload.addProperty("frequency_penalty", config.frequencyPenalty());
        if (config.seed() != null) {
            payload.addProperty("seed", config.seed());
        }
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", "reply with ok");
        messages.add(message);
        payload.add("messages", messages);
        return payload;
    }

    private static JsonObject buildToolProbePayload(RuntimeConfig config, boolean forceToolChoice) {
        JsonObject payload = buildCompletionPayload(config);
        JsonArray tools = new JsonArray();
        JsonObject functionTool = new JsonObject();
        functionTool.addProperty("type", "function");
        JsonObject function = new JsonObject();
        function.addProperty("name", TOOL_PROBE_NAME);
        function.addProperty("description", "Capability probe.");
        JsonObject parameters = new JsonObject();
        parameters.addProperty("type", "object");
        JsonObject properties = new JsonObject();
        JsonObject ping = new JsonObject();
        ping.addProperty("type", "string");
        properties.add("ping", ping);
        parameters.add("properties", properties);
        JsonArray required = new JsonArray();
        required.add("ping");
        parameters.add("required", required);
        function.add("parameters", parameters);
        functionTool.add("function", function);
        tools.add(functionTool);
        payload.add("tools", tools);

        JsonArray messages = new JsonArray();
        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", "You must call the %s tool exactly once before answering.".formatted(TOOL_PROBE_NAME));
        messages.add(systemMessage);
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", "Call the %s tool with ping=\"ok\". Do not answer with plain text first.".formatted(TOOL_PROBE_NAME));
        messages.add(userMessage);
        payload.add("messages", messages);

        if (forceToolChoice) {
            JsonObject toolChoice = new JsonObject();
            toolChoice.addProperty("type", "function");
            JsonObject functionChoice = new JsonObject();
            functionChoice.addProperty("name", TOOL_PROBE_NAME);
            toolChoice.add("function", functionChoice);
            payload.add("tool_choice", toolChoice);
        }
        return payload;
    }

    private static List<String> parseModelIds(String body) {
        JsonObject json = parseJson(body);
        if (json == null || !json.has("data") || !json.get("data").isJsonArray()) {
            return List.of();
        }

        List<String> ids = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("data")) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject model = element.getAsJsonObject();
            if (model.has("id")) {
                ids.add(model.get("id").getAsString());
            }
        }
        return ids;
    }

    private static JsonObject parseJson(String body) {
        try {
            JsonElement element = JsonParser.parseString(body);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (Exception exception) {
            return null;
        }
    }

    private static boolean isAuthFailure(IOException exception) {
        return false;
    }

    private static boolean looksLikeUnsupportedToolsError(String body) {
        String lower = body.toLowerCase(Locale.ROOT);
        return lower.contains("tools are not supported")
                || lower.contains("tool is not supported")
                || lower.contains("does not support tools")
                || lower.contains("function calling is not supported")
                || lower.contains("function call is not supported")
                || lower.contains("does not support function calling");
    }

    private static boolean looksLikeForcedToolChoiceUnsupportedError(String body) {
        String lower = body.toLowerCase(Locale.ROOT);
        return lower.contains("tool_choice")
                || lower.contains("being set to require")
                || lower.contains("force tool")
                || lower.contains("forced tool")
                || lower.contains("does not support being set to require");
    }

    private static String userFriendlyNetworkMessage(Exception exception) {
        if (exception instanceof HttpTimeoutException) {
            return "请求超时。";
        }
        if (exception instanceof ConnectException || exception instanceof UnknownHostException) {
            return "无法连接到目标地址。";
        }
        return "网络请求失败：" + exception.getMessage();
    }

    private static String trimBody(String body) {
        if (body == null) {
            return "";
        }
        String trimmed = body.replaceAll("\\s+", " ").trim();
        return trimmed.length() <= 160 ? trimmed : trimmed.substring(0, 160) + "...";
    }

    private record ModelProbeResult(boolean modelFound, boolean authFailed, String connectivityMessage, String modelMessage) {
    }

    private record ToolProbeResult(CapabilitySupport capabilitySupport, String message) {
    }

    private interface ProbeResponseInterpreter {
        ProbeHttpResult interpret(String body);
    }

    private record ProbeHttpResult(boolean success, boolean warning, String message) {
        static ProbeHttpResult success(String message) {
            return new ProbeHttpResult(true, false, message);
        }

        static ProbeHttpResult warning(String message) {
            return new ProbeHttpResult(false, true, message);
        }

        static ProbeHttpResult failure(String message) {
            return new ProbeHttpResult(false, false, message);
        }
    }
}
