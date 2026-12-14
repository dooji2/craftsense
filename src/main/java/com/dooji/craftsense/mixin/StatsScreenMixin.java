package com.dooji.craftsense.mixin;

import com.dooji.craftsense.ui.CraftSenseStatsListWidget;
import com.dooji.craftsense.ui.CraftSenseStatsTab;
import com.llamalad7.mixinextras.injector.ModifyReceiver;

import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StatsScreen.class)
public abstract class StatsScreenMixin extends Screen {
    @Shadow
    private MenuTabBar tabNavigationBar;

    @Unique
    private CraftSenseStatsListWidget craftSenseStats;

    @Unique
    private Tab craftSenseTab;

    protected StatsScreenMixin() {
        super(Component.empty());
    }

    @ModifyReceiver(method = "onStatsUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/tabs/MenuTabBar$Builder;build()Lnet/minecraft/client/gui/components/tabs/MenuTabBar;"))
    private MenuTabBar.Builder addCraftSenseTab(MenuTabBar.Builder builder) {
        craftSenseStats = new CraftSenseStatsListWidget(this.minecraft, this.width, this.height);
        craftSenseTab = new CraftSenseStatsTab(craftSenseStats);
        return builder.addTab(Component.translatable("screen.craftsense.stats"), craftSenseTab);
    }

    @Inject(method = "onStatsUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/tabs/MenuTabBar;selectTab(IZ)V", shift = At.Shift.AFTER))
    private void setCraftSenseTabActive(CallbackInfo ci) {
        tabNavigationBar.setTabActiveState(tabNavigationBar.getTabs().indexOf(craftSenseTab), !craftSenseStats.children().isEmpty());
    }
}