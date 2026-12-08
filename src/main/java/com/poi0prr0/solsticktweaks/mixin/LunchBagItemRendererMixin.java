package com.poi0prr0.solsticktweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.poi0prr0.solsticktweaks.client.LunchBagRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.tagtart.solstick.client.render.item.LunchBagItemRenderer", remap = false)
public abstract class LunchBagItemRendererMixin {

    @Redirect(
            method = "renderByItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"
            )
    )
    private void solstickcompat$renderSelectedFoodWithPlayer(
            ItemRenderer itemRenderer,
            ItemStack selectedFood,
            ItemDisplayContext displayContext,
            int packedLight,
            int packedOverlay,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Level level,
            int seed
    ) {
        LunchBagRenderContext.setActiveFood(selectedFood);
        try {
            itemRenderer.renderStatic(
                    Minecraft.getInstance().player,
                    selectedFood,
                    displayContext,
                    false,
                    poseStack,
                    bufferSource,
                    level,
                    packedLight,
                    packedOverlay,
                    seed
            );
        } finally {
            LunchBagRenderContext.clear();
        }
    }
}