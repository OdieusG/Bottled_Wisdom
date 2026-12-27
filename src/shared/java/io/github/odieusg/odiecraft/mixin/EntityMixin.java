package io.github.odieusg.odiecraft.mixin;

import io.github.odieusg.odiecraft.xp.XpRemoval;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A destroyed minecart or boat with a chest drops its stored XP. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void odiecraft$dropStoredXp(Entity.RemovalReason reason, CallbackInfo ci) {
        if (reason == Entity.RemovalReason.KILLED) {
            XpRemoval.entityKilled((Entity) (Object) this);
        }
    }
}
