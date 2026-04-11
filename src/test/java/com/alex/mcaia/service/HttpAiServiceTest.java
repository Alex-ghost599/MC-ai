package com.alex.mcaia.service;

import com.alex.mcaia.config.ProviderPreset;
import com.alex.mcaia.config.RuntimeConfig;
import com.alex.mcaia.config.ToolChoiceMode;
import com.alex.mcaia.context.GameContext;
import com.alex.mcaia.exception.ApiUnavailableException;
import com.alex.mcaia.exception.InvalidResponseException;
import com.alex.mcaia.prompt.PromptBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpAiServiceTest {
    @Test
    void sendsRequestAndParsesResponse() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"先补装备。\"}}]}");
        });
        server.start();

        try {
            HttpAiService service = new HttpAiService(new PromptBuilder(), () -> runtimeConfig(server, "local-key", 2_000));
            String reply = service.ask("这个怪能打吗？", sampleContext()).join();

            assertEquals("先补装备。", reply);
            assertEquals("Bearer local-key", authorization.get());
            assertTrue(body.get().contains("\"model\":\"qwen-plus\""));
            assertTrue(body.get().contains("\"top_p\":1.0"));
            assertTrue(body.get().contains("这个怪能打吗"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void failsOnInvalidResponse() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/chat/completions", exchange -> respond(exchange, 200, "{\"choices\":[]}"));
        server.start();

        try {
            HttpAiService service = new HttpAiService(new PromptBuilder(), () -> runtimeConfig(server, "", 2_000));
            CompletionException exception = org.junit.jupiter.api.Assertions.assertThrows(CompletionException.class, () -> service.ask("test", sampleContext()).join());
            assertInstanceOf(InvalidResponseException.class, exception.getCause());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void failsOnTimeout() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            try {
                Thread.sleep(200L);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            respond(exchange, 200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"ok\"}}]}");
        });
        server.start();

        try {
            HttpAiService service = new HttpAiService(new PromptBuilder(), () -> runtimeConfig(server, "", 50));
            CompletionException exception = org.junit.jupiter.api.Assertions.assertThrows(CompletionException.class, () -> service.ask("test", sampleContext()).join());
            assertInstanceOf(ApiUnavailableException.class, exception.getCause());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void failsOnConnectionError() {
        RuntimeConfig config = new RuntimeConfig(
                true,
                ProviderPreset.OLLAMA,
                "http://127.0.0.1:9/v1",
                "qwen-plus",
                100,
                100,
                0.2D,
                240,
                1.0D,
                0.0D,
                0.0D,
                null,
                false,
                false,
                "",
                "未配置",
                "system prompt",
                false,
                ToolChoiceMode.OFF,
                true,
                true,
                true,
                true,
                true,
                true,
                1_200
        );
        HttpAiService service = new HttpAiService(new PromptBuilder(), () -> config);

        CompletionException exception = org.junit.jupiter.api.Assertions.assertThrows(CompletionException.class, () -> service.ask("test", sampleContext()).join());
        assertInstanceOf(ApiUnavailableException.class, exception.getCause());
    }

    private static RuntimeConfig runtimeConfig(HttpServer server, String apiKey, int timeoutMs) {
        return new RuntimeConfig(
                true,
                ProviderPreset.CUSTOM,
                "http://127.0.0.1:%d/v1".formatted(server.getAddress().getPort()),
                "qwen-plus",
                timeoutMs,
                timeoutMs,
                0.2D,
                240,
                1.0D,
                0.0D,
                0.0D,
                null,
                false,
                false,
                apiKey,
                apiKey.isBlank() ? "未配置" : "本地配置",
                "system prompt",
                false,
                ToolChoiceMode.OFF,
                true,
                true,
                true,
                true,
                true,
                true,
                1_200
        );
    }

    private static GameContext sampleContext() {
        return new GameContext(
                "Alex",
                "minecraft:overworld",
                "1, 64, 1",
                "20.0",
                "20",
                "8",
                "minecraft:iron_sword",
                "(空)",
                "none",
                "(无)"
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
