package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpOrbs;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives every XP orb a chance to be soaked up by a nearby container. */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void bottledwisdom$soakUp(CallbackInfo ci) {
        XpOrbs.tick((ExperienceOrb) (Object) this);
    }
}
