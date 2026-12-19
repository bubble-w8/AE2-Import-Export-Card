package com.ultramega.ae2insertexportcard.item;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.util.ConfigInventory;
import appeng.util.ConfigManager;
import com.ultramega.ae2insertexportcard.util.UpgradeType;
import net.minecraft.world.item.ItemStack;

public class UpgradeHost implements IConfigurableObject {
    public static final String NBT_SELECTED_INVENTORY_SLOTS = "SelectedInventorySlots";
    private static final int INVENTORY_SLOT_COUNT = 36;

    public final ConfigInventory filterConfig = ConfigInventory.configTypes(18, this::updateFilter);
    private final IConfigManager configManager;
    private final IUpgradeInventory upgrades;
    private final IUpgradeInventory cards;
    private final int slot;
    private final ItemStack card;

    public UpgradeHost(UpgradeType type, WirelessTerminalMenuHost host) {
        cards = host.getUpgrades();
        int index = 0;
        while (index < cards.size() && !cards.getStackInSlot(index).is(type.getCard())) {
            index++;
        }
        slot = index;
        card = slot < cards.size() ? cards.getStackInSlot(slot) : ItemStack.EMPTY;
        configManager = new ConfigManager((manager, setting) -> {
            if (!card.isEmpty()) {
                manager.writeToNBT(card.getOrCreateTag());
                saveCard();
            }
        });
        configManager.registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        if (card.isEmpty()) {
            upgrades = UpgradeInventories.empty();
            return;
        }

        upgrades = UpgradeInventories.forItem(card, type == UpgradeType.EXPORT ? 3 : 2,
                (stack, inventory) -> {
                    // AE2 calls this callback before saving the nested inventory to the card.
                    inventory.writeToNBT(stack.getOrCreateTag(), "upgrades");
                    saveCard();
                });
        if (card.hasTag()) {
            configManager.readFromNBT(card.getTag());
            filterConfig.readFromChildTag(card.getTag(), "filterConfig");
        }
    }

    // AE2 deserializes a separate stack for each upgrade. Notify the outer inventory
    // so the next terminal host (including another WUT mode) sees this card's changes.
    private void saveCard() {
        if (!card.isEmpty() && cards.getStackInSlot(slot) == card) {
            cards.setItemDirect(slot, card);
        }
    }

    private void updateFilter() {
        if (!card.isEmpty()) {
            filterConfig.writeToChildTag(card.getOrCreateTag(), "filterConfig");
            saveCard();
        }
    }

    public void setSelectedInventorySlots(int[] selectedInventorySlots) {
        if (!card.isEmpty() && selectedInventorySlots.length == INVENTORY_SLOT_COUNT) {
            card.getOrCreateTag().putIntArray(NBT_SELECTED_INVENTORY_SLOTS, selectedInventorySlots.clone());
            saveCard();
        }
    }

    public int[] getSelectedInventorySlots() {
        if (card.hasTag()) {
            int[] selected = card.getTag().getIntArray(NBT_SELECTED_INVENTORY_SLOTS);
            if (selected.length == INVENTORY_SLOT_COUNT) {
                return selected.clone();
            }
        }
        return new int[INVENTORY_SLOT_COUNT];
    }

    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public IConfigManager getConfigManager() {
        return configManager;
    }
}
