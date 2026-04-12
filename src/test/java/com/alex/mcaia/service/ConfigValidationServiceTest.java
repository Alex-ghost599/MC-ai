package com.alex.mcaia.service;

import com.alex.mcaia.config.ProviderPreset;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.config.ToolChoiceMode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigValidationServiceTest {
    @Test
    void validatesModelsAndToolSupport() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", exchange -> respond(exchange, 200, "{\"data\":[{\"id\":\"qwen-plus\"}]}"));
        server.createContext("/v1/chat/completions", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("\"tool_choice\"")) {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"tool_calls\":[{\"id\":\"call_1\",\"type\":\"function\",\"function\":{\"name\":\"probe_capability\",\"arguments\":\"{\\\"ping\\\":\\\"ok\\\"}\"}}]}}]}");
            } else if (body.contains("\"tools\"")) {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"tool_calls\":[{\"id\":\"call_1\",\"type\":\"function\",\"function\":{\"name\":\"probe_capability\",\"arguments\":\"{\\\"ping\\\":\\\"ok\\\"}\"}}]}}]}");
            } else {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
            }
        });
        server.start();

        try {
            ConfigValidationService service = new ConfigValidationService();
            ConfigValidationResult result = service.validateBlocking(runtimeConfig(server));

            assertEquals(ValidationStatus.PASSED, result.status());
            assertEquals(CapabilitySupport.SUPPORTED, result.toolCapability());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void downgradesMissingModelsEndpointToWarning() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", exchange -> respond(exchange, 404, "{\"error\":\"missing\"}"));
        server.createContext("/v1/chat/completions", exchange -> respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}"));
        server.start();

        try {
            ConfigValidationService service = new ConfigValidationService();
            ConfigValidationResult result = service.validateBlocking(runtimeConfig(server));

            assertEquals(ValidationStatus.WARNING, result.status());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void marksUnsupportedToolsAsWarning() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", exchange -> respond(exchange, 200, "{\"data\":[{\"id\":\"qwen-plus\"}]}"));
        server.createContext("/v1/chat/completions", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("\"tools\"")) {
                respond(exchange, 400, "{\"error\":{\"message\":\"function calling is not supported\"}}");
            } else {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
            }
        });
        server.start();

        try {
            ConfigValidationService service = new ConfigValidationService();
            ConfigValidationResult result = service.validateBlocking(runtimeConfig(server));

            assertEquals(ValidationStatus.WARNING, result.status());
            assertEquals(CapabilitySupport.UNSUPPORTED, result.toolCapability());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void marksForcedToolChoiceFailureAsPartialSupport() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", exchange -> respond(exchange, 200, "{\"data\":[{\"id\":\"qwen-plus\"}]}"));
        server.createContext("/v1/chat/completions", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("\"tool_choice\"")) {
                respond(exchange, 400, "{\"error\":{\"message\":\"The tool_choice parameter does not support being set to require.\"}}");
            } else if (body.contains("\"tools\"")) {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"tool_calls\":[{\"id\":\"call_1\",\"type\":\"function\",\"function\":{\"name\":\"probe_capability\",\"arguments\":\"{\\\"ping\\\":\\\"ok\\\"}\"}}]}}]}");
            } else {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
            }
        });
        server.start();

        try {
            ConfigValidationService service = new ConfigValidationService();
            ConfigValidationResult result = service.validateBlocking(runtimeConfig(server));

            assertEquals(ValidationStatus.WARNING, result.status());
            assertEquals(CapabilitySupport.PARTIAL, result.toolCapability());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void marksAcceptedToolsWithoutToolCallsAsUnknown() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/models", exchange -> respond(exchange, 200, "{\"data\":[{\"id\":\"qwen-plus\"}]}"));
        server.createContext("/v1/chat/completions", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("\"tools\"")) {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
            } else {
                respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
            }
        });
        server.start();

        try {
            ConfigValidationService service = new ConfigValidationService();
            ConfigValidationResult result = service.validateBlocking(runtimeConfig(server));

            assertEquals(ValidationStatus.WARNING, result.status());
            assertEquals(CapabilitySupport.UNKNOWN, result.toolCapability());
        } finally {
            server.stop(0);
        }
    }

    private static RuntimeConfig runtimeConfig(HttpServer server) {
        return new RuntimeConfig(
                true,
                ProviderPreset.CUSTOM,
                "http://127.0.0.1:%d/v1".formatted(server.getAddress().getPort()),
                "qwen-plus",
                500,
                1_000,
                0.2D,
                240,
                1.0D,
                0.0D,
                0.0D,
                null,
                false,
                false,
                "local-key",
                "本地配置",
                "system prompt",
                true,
                ToolChoiceMode.AUTO,
                true,
                true,
                true,
                true,
                true,
                true,
                1_200
        );
    }

    private static void respond(HttpExchange exchange, int statusCode, String responseBody) throws IOException {
        byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, body.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(body);
        }
        exchange.close();
    }
}
