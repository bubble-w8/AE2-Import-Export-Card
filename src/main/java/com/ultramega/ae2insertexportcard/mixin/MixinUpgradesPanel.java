package com.ultramega.ae2insertexportcard.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.core.localization.GuiText;
import appeng.helpers.WirelessTerminalMenuHost;
import com.ultramega.ae2insertexportcard.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(UpgradesPanel.class)
public abstract class MixinUpgradesPanel {
    @Unique
    private boolean ae2InsertExportCard$wireless;

    @Inject(method = "<init>(Ljava/util/List;Lappeng/api/upgrades/IUpgradeableObject;)V",
            at = @At("TAIL"), remap = false, require = 1)
    private void ae2InsertExportCard$identifyPanel(List<Slot> slots, IUpgradeableObject target, CallbackInfo ci) {
        ae2InsertExportCard$wireless = target instanceof WirelessTerminalMenuHost host
                && host.getUpgrades().getMaxInstalled(ModItems.INSERT_CARD.get()) > 0;
    }

    // AE2 styles the first line as a header, but supplies upgrade names in identity-map order.
    @ModifyArg(method = "getTooltip", remap = false, require = 1,
            at = @At(value = "INVOKE", target = "Lappeng/client/gui/Tooltip;<init>(Ljava/util/List;)V"))
    private List<Component> ae2InsertExportCard$addHeader(List<Component> lines) {
        if (!ae2InsertExportCard$wireless) {
            return lines;
        }
        var result = new ArrayList<Component>(lines.size() + 1);
        result.add(GuiText.CompatibleUpgrades.text());
        lines.stream().sorted(Comparator.comparing(Component::getString)).forEach(result::add);
        return result;
    }
}
