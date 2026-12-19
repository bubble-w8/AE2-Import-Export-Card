package com.ultramega.ae2insertexportcard.mixin;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.patternaccess.PatternAccessTermScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.menu.AEBaseMenu;
import com.ultramega.ae2insertexportcard.screen.UpgradeItemButton;
import com.ultramega.ae2insertexportcard.util.UpgradeInterface;
import com.ultramega.ae2insertexportcard.util.UpgradeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ MEStorageScreen.class, PatternAccessTermScreen.class })
public abstract class MixinMEStorageScreen extends AEBaseScreen<AEBaseMenu> {
    @Unique
    private UpgradeItemButton ae2insertExportCard$insert;
    @Unique
    private UpgradeItemButton ae2insertExportCard$export;

    public MixinMEStorageScreen(AEBaseMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Inject(at = @At("TAIL"), method = "<init>", require = 1)
    private void ae2InsertExportCard$addButtons(CallbackInfo ci) {
        if (menu.getTarget() instanceof WirelessTerminalMenuHost) {
            var actions = (UpgradeInterface) menu;
            ae2insertExportCard$insert = addToLeftToolbar(new UpgradeItemButton(UpgradeType.INSERT, actions));
            ae2insertExportCard$export = addToLeftToolbar(new UpgradeItemButton(UpgradeType.EXPORT, actions));
        }
    }

    @Inject(at = @At("TAIL"), method = "updateBeforeRender", remap = false, require = 1)
    private void ae2InsertExportCard$updateButtons(CallbackInfo ci) {
        if (ae2insertExportCard$insert != null && menu.getTarget() instanceof WirelessTerminalMenuHost host) {
            ae2insertExportCard$insert.setVisibility(host.isUpgradedWith(UpgradeType.INSERT.getCard()));
            ae2insertExportCard$export.setVisibility(host.isUpgradedWith(UpgradeType.EXPORT.getCard()));
        }
    }
}
