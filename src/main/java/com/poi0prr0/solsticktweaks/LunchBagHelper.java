package com.poi0prr0.solsticktweaks;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

public final class LunchBagHelper {
    public static final int SLOT_COUNT = 7;
    private static final ResourceLocation LUNCH_BAG_ID = ResourceLocation.fromNamespaceAndPath("solstick", "lunch_bag");
    private static final ResourceLocation CONTENTS_ID = ResourceLocation.fromNamespaceAndPath("solstick", "lunch_bag_contents");
    private static final ResourceLocation SELECTED_SLOT_ID = ResourceLocation.fromNamespaceAndPath("solstick", "lunch_bag_selected_slot");

    private LunchBagHelper() {
    }

    public static boolean isLunchBag(ItemStack stack) {
        return !stack.isEmpty() && LUNCH_BAG_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static NonNullList<ItemStack> getStoredItems(ItemStack lunchBag) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        DataComponentType<ItemContainerContents> contentsType = getContentsComponent();
        if (contentsType == null) {
            return items;
        }
        ItemContainerContents contents = lunchBag.getOrDefault(contentsType, ItemContainerContents.EMPTY);
        contents.copyInto(items);
        return items;
    }

    public static int getSelectedSlot(ItemStack lunchBag) {
        DataComponentType<Integer> selectedSlotType = getSelectedSlotComponent();
        if (selectedSlotType == null) {
            return 0;
        }
        return lunchBag.getOrDefault(selectedSlotType, 0);
    }

    public static void setSelectedSlot(ItemStack lunchBag, int slot) {
        DataComponentType<Integer> selectedSlotType = getSelectedSlotComponent();
        if (selectedSlotType != null && slot >= 0 && slot < SLOT_COUNT) {
            lunchBag.set(selectedSlotType, slot);
        }
    }

    public static int findNextOccupiedSlot(NonNullList<ItemStack> items, int currentSlot, int direction) {
        int step = direction >= 0 ? 1 : -1;
        int start = (currentSlot >= 0 && currentSlot < SLOT_COUNT)
                ? currentSlot
                : (step > 0 ? SLOT_COUNT - 1 : 0);

        for (int i = 1; i <= SLOT_COUNT; i++) {
            int candidate = Math.floorMod(start + step * i, SLOT_COUNT);
            if (!items.get(candidate).isEmpty()) {
                return candidate;
            }
        }
        return -1;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static DataComponentType<ItemContainerContents> getContentsComponent() {
        return (DataComponentType<ItemContainerContents>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(CONTENTS_ID);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static DataComponentType<Integer> getSelectedSlotComponent() {
        return (DataComponentType<Integer>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(SELECTED_SLOT_ID);
    }
}