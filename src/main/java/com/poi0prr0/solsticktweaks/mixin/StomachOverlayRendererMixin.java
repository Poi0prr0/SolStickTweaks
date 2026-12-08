package com.poi0prr0.solsticktweaks.mixin;

import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "com.tagtart.solstick.client.overlay.StomachOverlayRenderer", remap = false)
public abstract class StomachOverlayRendererMixin {

    @ModifyArg(
            method = {
                    "createLayout",
                    "getNextToExitWidth",
                    "getFoodValueSummaryWidth",
                    "renderNextToExit"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"),
            index = 0
    )
    private static String solstickcompat$translateMeasuredText(String text) {
        return solstickcompat$translate(text);
    }

    @ModifyArg(
            method = {
                    "renderTitle",
                    "renderNextToExit"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"
            ),
            index = 1
    )
    private static String solstickcompat$translateDrawnText(String text) {
        return solstickcompat$translate(text);
    }

    @ModifyArg(
            method = {
                    "getNextToExitWidth",
                    "renderNextToExit",
                    "renderFoodValueSummary"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            ),
            index = 0
    )
    private static String solstickcompat$translateComponentLiteral(String text) {
        return solstickcompat$translate(text);
    }

    @Unique
    private static String solstickcompat$translate(String text) {
        return switch (text) {
            case "Stomach Queue" -> I18n.get("gui.solstick.stomach_queue");
            case "is next to exit" -> I18n.get("gui.solstick.next_to_exit");
            case " is next to exit" -> I18n.get("gui.solstick.is_next_to_exit");
            case " - (empty)" -> I18n.get("gui.solstick.empty");
            default -> text;
        };
    }
}