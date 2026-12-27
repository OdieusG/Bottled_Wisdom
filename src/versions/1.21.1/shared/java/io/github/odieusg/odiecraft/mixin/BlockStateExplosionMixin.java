package io.github.odieusg.odiecraft.mixin;

import io.github.odieusg.odiecraft.xp.XpRemoval;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

/** Marks block removals that happen inside an explosion. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateExplosionMixin {
    @Inject(method = "onExplosionHit", at = @At("HEAD"))
    private void odiecraft$begin(Level level, BlockPos pos, Explosion explosion,
                                 BiConsumer<ItemStack, BlockPos> onHit, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            XpRemoval.beginExplosion(serverLevel, pos);
        }
    }

    @Inject(method = "onExplosionHit", at = @At("RETURN"))
    private void odiecraft$end(Level level, BlockPos pos, Explosion explosion,
                               BiConsumer<ItemStack, BlockPos> onHit, CallbackInfo ci) {
        XpRemoval.endExplosion();
    }
}
