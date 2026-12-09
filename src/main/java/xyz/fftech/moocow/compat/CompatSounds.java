package xyz.fftech.moocow.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Sound events whose name changed between the supported Minecraft versions.
 * Looked up once by reflection (newest name first) so the same jar runs on 26.1 to 26.4.
 */
public final class CompatSounds {
    private static SoundEvent slimeBlockBreak;

    private CompatSounds() {
    }

    /** The slime block break sound; falls back to the slime squish sound if neither name exists. */
    public static SoundEvent slimeBlockBreak() {
        SoundEvent sound = slimeBlockBreak;
        if (sound == null) {
            sound = findSlimeBlockBreak();
            slimeBlockBreak = sound;
        }
        return sound;
    }

    private static SoundEvent findSlimeBlockBreak() {
        SoundEvent sound = slimeBlockBreak264();
        if (sound == null) {
            sound = slimeBlockBreak261();
        }
        return sound != null ? sound : SoundEvents.SLIME_SQUISH;
    }

    /** 26.4+: SoundEvents.SLIME_BLOCK is a BlockSoundCollection of Optional<Holder<SoundEvent>>. */
    @VersionGated("26.4+")
    private static SoundEvent slimeBlockBreak264() {
        try {
            Field field = SoundEvents.class.getField("SLIME_BLOCK");
            Object collection = field.get(null);
            Method breakSound = collection.getClass().getMethod("breakSound");
            Object value = breakSound.invoke(collection);
            if (value instanceof Optional<?> optional && optional.isPresent() && optional.get() instanceof Holder<?> holder
                && holder.value() instanceof SoundEvent event) {
                return event;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return null;
    }

    /** 26.1 to 26.3: SoundEvents.SLIME_BLOCK_BREAK is a plain SoundEvent. */
    @VersionGated("26.1-26.3")
    private static SoundEvent slimeBlockBreak261() {
        try {
            Object value = SoundEvents.class.getField("SLIME_BLOCK_BREAK").get(null);
            return value instanceof SoundEvent event ? event : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
