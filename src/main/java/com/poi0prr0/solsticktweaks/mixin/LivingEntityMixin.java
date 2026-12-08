package com.poi0prr0.solsticktweaks.mixin;

import com.poi0prr0.solsticktweaks.client.LunchBagRenderContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "getUseItem", at = @At("HEAD"), cancellable = true)
    private void solstickcompat$useActiveLunchBagFood(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack activeFood = LunchBagRenderContext.getActiveFood();
        if (activeFood != null && !activeFood.isEmpty()) {
            cir.setReturnValue(activeFood);
        }
    }
}