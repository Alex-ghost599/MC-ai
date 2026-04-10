package com.alex.mcaia.service;

import com.alex.mcaia.context.GameContext;

import java.util.concurrent.CompletableFuture;

public interface AiService {
    CompletableFuture<String> ask(String question, GameContext gameContext);
}
