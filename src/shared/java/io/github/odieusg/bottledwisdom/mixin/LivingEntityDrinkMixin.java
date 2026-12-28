package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpBottles;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives a filled XP bottle's stored amount when a player finishes drinking it. */
@Mixin(LivingEntity.class)
abstract class LivingEntityDrinkMixin {
    @Shadow
    protected ItemStack useItem;

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void bottledwisdom$drinkXpBottle(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && player.isUsingItem() && !useItem.isEmpty()) {
            XpBottles.drink(player, useItem);
        }
    }
}
