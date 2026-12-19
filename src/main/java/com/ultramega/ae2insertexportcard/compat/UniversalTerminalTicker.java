package com.ultramega.ae2insertexportcard.compat;

import de.mari_023.ae2wtlib.AE2wtlib;
import de.mari_023.ae2wtlib.wut.WUTHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import top.theillusivec4.curios.api.CuriosApi;

public final class UniversalTerminalTicker {
    private UniversalTerminalTicker() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(UniversalTerminalTicker::onPlayerTick);
    }

    // ItemWUT overrides inventoryTick and forwards Curios ticks with a dummy slot of 0.
    // Process both locations once here, independently of the addon's magnet card tick.
    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(AE2wtlib.UNIVERSAL_TERMINAL)) {
                tick(player, stack, slot);
            }
        }
        var curios = CuriosApi.getCuriosHelper().getCuriosHandler(player).orElse(null);
        if (curios == null) {
            return;
        }
        for (var group : curios.getCurios().values()) {
            var equipped = group.getStacks();
            for (int slot = 0; slot < equipped.getSlots(); slot++) {
                ItemStack stack = equipped.getStackInSlot(slot);
                if (stack.is(AE2wtlib.UNIVERSAL_TERMINAL)) {
                    // AE2WTLib uses a null inventory slot for equipped terminals.
                    tick(player, stack, null);
                }
            }
        }
    }

    private static void tick(ServerPlayer player, ItemStack stack, Integer slot) {
        if (!WirelessTerminalTicker.hasWork(stack)) {
            return;
        }
        var terminal = WUTHandler.wirelessTerminals.get(WUTHandler.getCurrentTerminal(stack));
        if (terminal != null) {
            var host = terminal.wTMenuHostFactory().create(player, slot, stack, (p, menu) -> {});
            WirelessTerminalTicker.tick(host, player);
        }
    }
}
