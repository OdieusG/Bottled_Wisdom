package io.github.odieusg.bottledwisdom.mixin;

import io.github.odieusg.bottledwisdom.xp.XpRemoval;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Any time a block entity is removed (mined, blown up, replaced), its stored XP drops. */
@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Inject(method = "removeBlockEntity", at = @At("HEAD"))
    private void bottledwisdom$dropStoredXp(BlockPos pos, CallbackInfo ci) {
        LevelChunk chunk = (LevelChunk) (Object) this;
        if (chunk.getLevel() instanceof ServerLevel level) {
            XpRemoval.blockEntityRemoved(level, chunk.getBlockEntities().get(pos));
        }
    }
}
