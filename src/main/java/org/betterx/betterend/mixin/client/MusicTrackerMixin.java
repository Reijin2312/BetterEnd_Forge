package org.betterx.betterend.mixin.client;

import org.betterx.betterend.client.ClientOptions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicTrackerMixin {
    @Unique private static final float be_FADE_STEP = 0.01F;

    @Shadow @Final private Minecraft minecraft;
    @Shadow private SoundInstance currentMusic;

    @Unique private SoundInstance be_fadingMusic;
    @Unique private float be_gain = 1.0F;

    @Unique
    private boolean be_blendingEnabled(Music music) {
        return music != Musics.MENU && music != Musics.CREDITS && music != Musics.END_BOSS
                && minecraft.player != null && minecraft.level != null
                && minecraft.level.dimension() == Level.END && ClientOptions.blendBiomeMusic();
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0)
    private Music be_blendBiomeTransition(Music target) {
        if (!be_blendingEnabled(target)) {
            if (be_fadingMusic != null && be_fadingMusic == currentMusic) {
                be_setGain(1.0F);
            }
            be_fadingMusic = null;
            return target;
        }

        if (!(currentMusic instanceof AbstractSoundInstanceAccessor)
                || !minecraft.getSoundManager().isActive(currentMusic)) {
            be_fadingMusic = null;
            return target;
        }

        if (be_fadingMusic != currentMusic) {
            be_fadingMusic = currentMusic;
            be_gain = 1.0F;
        }

        boolean replacing = target.replaceCurrentMusic()
                && !target.getEvent().value().getLocation().equals(currentMusic.getLocation());
        if (replacing) {
            if (be_gain > be_FADE_STEP) {
                be_setGain(Math.max(be_FADE_STEP, be_gain - be_FADE_STEP));
                return new Music(target.getEvent(), target.getMinDelay(), target.getMaxDelay(), false);
            }
        } else if (be_gain < 1.0F) {
            be_setGain(Math.min(1.0F, be_gain + be_FADE_STEP));
        }
        return target;
    }

    @Inject(method = "startPlaying", at = @At("TAIL"))
    private void be_beginFadeIn(Music music, CallbackInfo ci) {
        if (be_blendingEnabled(music)
                && currentMusic instanceof AbstractSoundInstanceAccessor) {
            be_fadingMusic = currentMusic;
            // A zero gain stops the sound channel in Minecraft 1.20.1.
            be_setGain(be_FADE_STEP);
        }
    }

    @Unique
    private void be_setGain(float gain) {
        be_gain = gain;
        if (be_fadingMusic instanceof AbstractSoundInstanceAccessor accessor) {
            accessor.setVolume(gain);
            minecraft.getSoundManager().updateSourceVolume(
                    be_fadingMusic.getSource(),
                    minecraft.options.getSoundSourceVolume(be_fadingMusic.getSource())
            );
        }
    }
}
