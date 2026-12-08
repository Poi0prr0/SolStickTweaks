package com.poi0prr0.solsticktweaks.mixin;

import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.tagtart.solstick.client.overlay.LunchBagOverlayRenderer", remap = false)
public abstract class LunchBagOverlayRendererMixin {

    @ModifyVariable(method = "drawCenteredText", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static String solstickcompat$translateOverlayText(String text) {
        if ("Best Food First".equals(text)) {
            return I18n.get("gui.solstick.best_food_first");
        }
        return text;
    }
}