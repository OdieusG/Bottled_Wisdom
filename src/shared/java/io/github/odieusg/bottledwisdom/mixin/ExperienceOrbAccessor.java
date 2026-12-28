package io.github.odieusg.bottledwisdom.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Vanilla merges nearby orbs of the same value; {@code count} is how many are merged. */
@Mixin(ExperienceOrb.class)
public interface ExperienceOrbAccessor {
    @Accessor("count")
    int bottledwisdom$getCount();
}
