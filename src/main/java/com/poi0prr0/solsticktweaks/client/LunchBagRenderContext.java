package com.poi0prr0.solsticktweaks.client;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class LunchBagRenderContext {
    private static final ThreadLocal<ItemStack> ACTIVE_FOOD = new ThreadLocal<>();

    private LunchBagRenderContext() {
    }

    public static void setActiveFood(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            ACTIVE_FOOD.remove();
        } else {
            ACTIVE_FOOD.set(stack);
        }
    }

    @Nullable
    public static ItemStack getActiveFood() {
        return ACTIVE_FOOD.get();
    }

    public static void clear() {
        ACTIVE_FOOD.remove();
    }
}