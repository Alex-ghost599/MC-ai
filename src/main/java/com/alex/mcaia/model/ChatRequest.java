package com.alex.mcaia.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public record ChatRequest(
        String model,
        double temperature,
        @SerializedName("max_tokens") int maxTokens,
        @SerializedName("top_p") Double topP,
        @SerializedName("presence_penalty") Double presencePenalty,
        @SerializedName("frequency_penalty") Double frequencyPenalty,
        Integer seed,
        List<ChatMessage> messages
) {
}
