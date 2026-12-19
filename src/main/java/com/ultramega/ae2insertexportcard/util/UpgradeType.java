package com.ultramega.ae2insertexportcard.util;

import com.ultramega.ae2insertexportcard.AE2InsertExportCard;
import com.ultramega.ae2insertexportcard.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public enum UpgradeType {
    INSERT(0, "insert"),
    EXPORT(1, "export");

    private final int id;
    private final String name;

    UpgradeType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public Item getCard() {
        return this == INSERT ? ModItems.INSERT_CARD.get() : ModItems.EXPORT_CARD.get();
    }

    public Component getTitle() {
        return Component.translatable("item." + AE2InsertExportCard.MOD_ID + "." + name + "_card");
    }

    public String getName() {
        return name;
    }
}
