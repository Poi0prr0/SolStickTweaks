package com.poi0prr0.solsticktweaks.mixin;

import com.poi0prr0.solsticktweaks.LunchBagHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.tagtart.solstick.item.custom.LunchBagItem", remap = false)
public abstract class LunchBagItemMixin {

    @Shadow
    private static NonNullList<ItemStack> getStoredItems(ItemStack lunchBag) {
        throw new AssertionError();
    }

    @Shadow
    private static void setStoredItems(ItemStack lunchBag, NonNullList<ItemStack> storedItems) {
        throw new AssertionError();
    }

    @Inject(method = "removeFirstStoredStack", at = @At("HEAD"), cancellable = true)
    private static void solstickcompat$removeSelectedStoredStack(ItemStack lunchBag, CallbackInfoReturnable<ItemStack> cir) {
        int selectedSlot = LunchBagHelper.getSelectedSlot(lunchBag);
        if (selectedSlot < 0 || selectedSlot >= LunchBagHelper.SLOT_COUNT) {
            return;
        }

        NonNullList<ItemStack> storedItems = getStoredItems(lunchBag);
        ItemStack selectedStack = storedItems.get(selectedSlot);
        if (selectedStack.isEmpty()) {
            return;
        }

        storedItems.set(selectedSlot, ItemStack.EMPTY);
        setStoredItems(lunchBag, storedItems);

        int nextOccupied = LunchBagHelper.findNextOccupiedSlot(storedItems, selectedSlot, 1);
        if (nextOccupied >= 0) {
            LunchBagHelper.setSelectedSlot(lunchBag, nextOccupied);
        }

        cir.setReturnValue(selectedStack);
    }
}