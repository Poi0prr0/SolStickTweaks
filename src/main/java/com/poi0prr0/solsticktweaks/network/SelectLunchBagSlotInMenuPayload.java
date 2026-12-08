package com.poi0prr0.solsticktweaks.network;

import com.poi0prr0.solsticktweaks.LunchBagHelper;
import com.poi0prr0.solsticktweaks.SOLStickTweaks;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = SOLStickTweaks.MODID)
public record SelectLunchBagSlotInMenuPayload(int containerId, int slotIndex, int selectedSlot) implements CustomPacketPayload {
    public static final Type<SelectLunchBagSlotInMenuPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SOLStickTweaks.MODID, "select_lunch_bag_slot_in_menu")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectLunchBagSlotInMenuPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SelectLunchBagSlotInMenuPayload::containerId,
            ByteBufCodecs.VAR_INT,
            SelectLunchBagSlotInMenuPayload::slotIndex,
            ByteBufCodecs.VAR_INT,
            SelectLunchBagSlotInMenuPayload::selectedSlot,
            SelectLunchBagSlotInMenuPayload::new
    );

    @Override
    public Type<SelectLunchBagSlotInMenuPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(TYPE, STREAM_CODEC, SelectLunchBagSlotInMenuPayload::handle);
    }

    public static void handle(SelectLunchBagSlotInMenuPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (serverPlayer.containerMenu == null || serverPlayer.containerMenu.containerId != payload.containerId()) {
                return;
            }
            if (payload.slotIndex() < 0 || payload.slotIndex() >= serverPlayer.containerMenu.slots.size()) {
                return;
            }
            if (payload.selectedSlot() < 0 || payload.selectedSlot() >= LunchBagHelper.SLOT_COUNT) {
                return;
            }

            Slot slot = serverPlayer.containerMenu.getSlot(payload.slotIndex());
            ItemStack stack = slot.getItem();
            if (!LunchBagHelper.isLunchBag(stack)) {
                return;
            }

            NonNullList<ItemStack> storedItems = LunchBagHelper.getStoredItems(stack);
            if (storedItems.get(payload.selectedSlot()).isEmpty()) {
                return;
            }

            LunchBagHelper.setSelectedSlot(stack, payload.selectedSlot());
            slot.setChanged();
        });
    }
}