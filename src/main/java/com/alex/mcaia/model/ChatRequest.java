package com.alex.mcaia.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public record ChatRequest(
        String model,
        double temperature,
        @SerializedName("max_tokens") int maxTokens,
        List<ChatMessage> messages
) {
}
