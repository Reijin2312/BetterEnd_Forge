package org.betterx.betterend.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Shadow public LocalPlayer player;

    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void be_getEndBiomeMusic(CallbackInfoReturnable<Music> info) {
        if (info.getReturnValue() == Musics.END && player != null && player.level().dimension() == Level.END) {
            player.level().getBiome(player.blockPosition()).value().getBackgroundMusic().ifPresent(info::setReturnValue);
        }
    }
}
