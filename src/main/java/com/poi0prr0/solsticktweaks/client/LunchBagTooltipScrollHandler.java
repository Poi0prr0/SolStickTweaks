package com.poi0prr0.solsticktweaks.client;

import com.poi0prr0.solsticktweaks.LunchBagHelper;
import com.poi0prr0.solsticktweaks.SOLStickTweaks;
import com.poi0prr0.solsticktweaks.network.SelectLunchBagSlotInMenuPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = SOLStickTweaks.MODID, value = Dist.CLIENT)
public final class LunchBagTooltipScrollHandler {
    private LunchBagTooltipScrollHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (event.getScrollDeltaY() == 0.0D) {
            return;
        }
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> containerScreen)) {
            return;
        }

        Slot hoveredSlot = containerScreen.getSlotUnderMouse();
        if (hoveredSlot == null || !hoveredSlot.hasItem()) {
            return;
        }

        ItemStack stack = hoveredSlot.getItem();
        if (!LunchBagHelper.isLunchBag(stack)) {
            return;
        }

        NonNullList<ItemStack> storedItems = LunchBagHelper.getStoredItems(stack);
        int currentSlot = LunchBagHelper.getSelectedSlot(stack);
        int direction = event.getScrollDeltaY() > 0.0D ? -1 : 1;
        int nextSlot = LunchBagHelper.findNextOccupiedSlot(storedItems, currentSlot, direction);
        if (nextSlot < 0) {
            return;
        }

        LunchBagHelper.setSelectedSlot(stack, nextSlot);
        event.setCanceled(true);

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.getConnection() == null) {
            return;
        }

        if (containerScreen instanceof CreativeModeInventoryScreen) {
            syncCreativeSlot(minecraft, player, hoveredSlot, stack);
        } else {
            PacketDistributor.sendToServer(new SelectLunchBagSlotInMenuPayload(
                    containerScreen.getMenu().containerId,
                    hoveredSlot.index,
                    nextSlot
            ));
        }
    }

    private static void syncCreativeSlot(Minecraft minecraft, Player player, Slot hoveredSlot, ItemStack stack) {
        if (minecraft.gameMode == null || hoveredSlot.container != player.getInventory()) {
            return;
        }
        int containerSlot = hoveredSlot.getContainerSlot();
        int inventoryMenuSlot = -1;
        if (containerSlot >= 0 && containerSlot < 9) {
            inventoryMenuSlot = 36 + containerSlot;
        } else if (containerSlot >= 9 && containerSlot < 36) {
            inventoryMenuSlot = containerSlot;
        } else if (containerSlot == 40) {
            inventoryMenuSlot = 45;
        }
        if (inventoryMenuSlot >= 0) {
            minecraft.gameMode.handleCreativeModeItemAdd(stack, inventoryMenuSlot);
        }
    }
}