package com.alex.mcaia.context;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

public final class GameContextCollector {
    public GameContext collect(Minecraft minecraft) {
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            throw new IllegalStateException("Current game context is unavailable.");
        }

        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;

        return new GameContext(
                player.getGameProfile().getName(),
                level.dimension().location().toString(),
                "%d, %d, %d".formatted((int) Math.floor(player.getX()), (int) Math.floor(player.getY()), (int) Math.floor(player.getZ())),
                String.format(Locale.ROOT, "%.1f", player.getHealth()),
                Integer.toString(player.getFoodData().getFoodLevel()),
                Integer.toString(player.getArmorValue()),
                itemName(player.getMainHandItem()),
                itemName(player.getOffhandItem()),
                resolveTargetType(minecraft.hitResult),
                resolveTargetName(minecraft, minecraft.hitResult)
        );
    }

    private static String itemName(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return "(空)";
        }

        return ForgeRegistries.ITEMS.getKey(itemStack.getItem()) != null
                ? ForgeRegistries.ITEMS.getKey(itemStack.getItem()).toString()
                : itemStack.getHoverName().getString();
    }

    private static String resolveTargetType(HitResult hitResult) {
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            return "none";
        }
        if (hitResult instanceof EntityHitResult) {
            return "entity";
        }
        if (hitResult instanceof BlockHitResult) {
            return "block";
        }
        return hitResult.getType().name().toLowerCase(Locale.ROOT);
    }

    private static String resolveTargetName(Minecraft minecraft, HitResult hitResult) {
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            return "(无)";
        }
        if (hitResult instanceof EntityHitResult entityHitResult) {
            Entity entity = entityHitResult.getEntity();
            return ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()) != null
                    ? ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).toString()
                    : entity.getName().getString();
        }
        if (hitResult instanceof BlockHitResult blockHitResult && minecraft.level != null) {
            return ForgeRegistries.BLOCKS.getKey(minecraft.level.getBlockState(blockHitResult.getBlockPos()).getBlock()) != null
                    ? ForgeRegistries.BLOCKS.getKey(minecraft.level.getBlockState(blockHitResult.getBlockPos()).getBlock()).toString()
                    : blockHitResult.getType().name();
        }
        return hitResult.getType().name();
    }
}
