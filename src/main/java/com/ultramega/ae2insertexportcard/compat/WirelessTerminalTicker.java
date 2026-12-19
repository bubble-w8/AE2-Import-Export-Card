package com.ultramega.ae2insertexportcard.compat;

import appeng.helpers.WirelessTerminalMenuHost;
import appeng.items.tools.powered.WirelessTerminalItem;
import com.ultramega.ae2insertexportcard.AE2InsertExportCard;
import com.ultramega.ae2insertexportcard.item.UpgradeHost;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class WirelessTerminalTicker {
    private WirelessTerminalTicker() {
    }

    // Check the serialized cards before constructing a menu host and looking up the grid.
    static boolean hasWork(ItemStack stack) {
        var tag = stack.getTag();
        if (tag == null || !tag.contains("upgrades", Tag.TAG_LIST)) {
            return false;
        }
        var cards = tag.getList("upgrades", Tag.TAG_COMPOUND);
        for (int i = 0; i < cards.size(); i++) {
            var entry = cards.getCompound(i);
            String id = entry.getString("id");
            if (!(AE2InsertExportCard.MOD_ID + ":insert_card").equals(id)
                    && !(AE2InsertExportCard.MOD_ID + ":export_card").equals(id)) {
                continue;
            }
            if (entry.contains("tag", Tag.TAG_COMPOUND)) {
                for (int selection : entry.getCompound("tag").getIntArray(UpgradeHost.NBT_SELECTED_INVENTORY_SLOTS)) {
                    if (selection > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void tick(ItemStack stack, ServerPlayer player, int slotId) {
        if (!(stack.getItem() instanceof WirelessTerminalItem terminal) || !hasWork(stack)) {
            return;
        }

        if (terminal.getMenuHost(player, slotId, stack, null) instanceof WirelessTerminalMenuHost host) {
            tick(host, player);
        }
    }

    static void tick(WirelessTerminalMenuHost host, ServerPlayer player) {
        if (!host.rangeCheck()) {
            return;
        }

        var node = host.getActionableNode();
        if (node != null) {
            AE2InsertExportCard.tickWireless(host, node, player);
        }
    }
}
