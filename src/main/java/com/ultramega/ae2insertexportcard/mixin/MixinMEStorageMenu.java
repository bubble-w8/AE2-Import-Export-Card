package com.ultramega.ae2insertexportcard.mixin;

import appeng.helpers.WirelessTerminalMenuHost;
import appeng.menu.AEBaseMenu;
import appeng.menu.MenuOpener;
import appeng.menu.implementations.PatternAccessTermMenu;
import appeng.menu.me.common.MEStorageMenu;
import com.ultramega.ae2insertexportcard.container.UpgradeContainerMenu;
import com.ultramega.ae2insertexportcard.util.UpgradeInterface;
import com.ultramega.ae2insertexportcard.util.UpgradeType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ MEStorageMenu.class, PatternAccessTermMenu.class })
public abstract class MixinMEStorageMenu extends AEBaseMenu implements UpgradeInterface {
    @Unique
    private static final String INSERT_MENU = "insertMenu";
    @Unique
    private static final String EXPORT_MENU = "exportMenu";

    public MixinMEStorageMenu(MenuType<?> menuType, int id, Inventory playerInventory, Object host) {
        super(menuType, id, playerInventory, host);
    }

    // Only hook the full constructors. The shorter overloads delegate to these.
    @Inject(at = @At("TAIL"), method = {
            "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/api/storage/ITerminalHost;Z)V",
            "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/api/util/IConfigurableObject;Z)V"
    }, remap = false, require = 1)
    private void ae2InsertExportCard$registerActions(CallbackInfo ci) {
        if (itemMenuHost instanceof WirelessTerminalMenuHost) {
            registerClientAction(INSERT_MENU, () -> ae2InsertExportCard$openMenu(UpgradeType.INSERT));
            registerClientAction(EXPORT_MENU, () -> ae2InsertExportCard$openMenu(UpgradeType.EXPORT));
        }
    }

    @Override
    public void ae2InsertExportCard$openMenu(UpgradeType type) {
        if (!(itemMenuHost instanceof WirelessTerminalMenuHost host) || !host.isUpgradedWith(type.getCard())) {
            return;
        }
        if (isClientSide()) {
            sendClientAction(type == UpgradeType.INSERT ? INSERT_MENU : EXPORT_MENU);
            return;
        }
        MenuOpener.open(type == UpgradeType.INSERT ? UpgradeContainerMenu.TYPE_INSERT : UpgradeContainerMenu.TYPE_EXPORT,
                getPlayer(), getLocator());
    }
}
