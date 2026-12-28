package io.github.odieusg.odiecraft.mixin;

import io.github.odieusg.odiecraft.xp.XpLookPopup;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/** Runs the sneak-and-look XP popup once per server tick. */
@Mixin(MinecraftServer.class)
abstract class MinecraftServerTickMixin {
    @Inject(method = "tickServer", at = @At("TAIL"))
    private void odiecraft$lookPopup(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        XpLookPopup.tick((MinecraftServer) (Object) this);
    }
}
