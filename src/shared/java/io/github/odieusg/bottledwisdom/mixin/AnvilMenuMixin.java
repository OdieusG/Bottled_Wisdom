package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.BottledWisdomRuntime;
import io.github.odieusg.bottledwisdom.xp.XpAnvil;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Combines two filled XP bottles in an anvil; the server's result shows on vanilla clients too. */
@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin {
    @Shadow
    @Final
    private DataSlot cost;

    @Shadow
    private int repairItemCountCost;

    @Inject(method = "createResult", at = @At("RETURN"))
    private void bottledwisdom$combineBottles(CallbackInfo ci) {
        ItemCombinerMenuAccessor menu = (ItemCombinerMenuAccessor) this;
        Container inputs = menu.bottledwisdom$inputSlots();
        ItemStack combined = XpAnvil.combine(inputs.getItem(0), inputs.getItem(1));
        if (combined != null) {
            menu.bottledwisdom$resultSlots().setItem(0, combined);
            cost.set(BottledWisdomRuntime.settings().anvilCombineCost());
            repairItemCountCost = 1;
        }
    }
}
