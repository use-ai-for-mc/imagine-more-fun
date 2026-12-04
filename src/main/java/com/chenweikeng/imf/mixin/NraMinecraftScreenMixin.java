package com.chenweikeng.imf.mixin;

import com.chenweikeng.imf.nra.tracker.OtherPlayerStatsTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class NraMinecraftScreenMixin {
  @Shadow private Screen screen;

  @Inject(method = "setScreen", at = @At("HEAD"))
  private void nra$onSetScreenHead(Screen newScreen, CallbackInfo ci) {
    if (newScreen == null
        && screen instanceof AbstractContainerScreen
        && OtherPlayerStatsTracker.getInstance().isRideStatsActive()) {
      OtherPlayerStatsTracker.getInstance().setRideStatsActive(false);
    }
  }
}
