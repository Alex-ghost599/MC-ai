package com.alex.mcaia.context;

import java.util.List;

public record GameContext(
        String playerName,
        String dimensionId,
        String position,
        String health,
        String hunger,
        String armor,
        String mainHandItem,
        String offHandItem,
        String targetType,
        String targetName
) {
    public List<String> toPromptLines() {
        return List.of(
                "玩家: " + playerName,
                "维度: " + dimensionId,
                "坐标: " + position,
                "生命值: " + health,
                "饥饿值: " + hunger,
                "护甲值: " + armor,
                "主手物品: " + mainHandItem,
                "副手物品: " + offHandItem,
                "当前目标类型: " + targetType,
                "当前目标名称: " + targetName
        );
    }
}
