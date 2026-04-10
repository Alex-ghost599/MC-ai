package com.alex.mcaia.model;

import java.util.List;

public record ChatResponse(List<ChatChoice> choices) {
}
