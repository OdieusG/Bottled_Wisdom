package io.github.odieusg.bottledwisdom.fabric;

import com.mojang.serialization.Codec;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.XpStore;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Stored XP saved with the block or entity through Fabric's data attachments. */
public final class FabricXpStore implements XpStore {
    public static final AttachmentType<Integer> XP =
            AttachmentRegistry.createPersistent(ResourceLocation.fromNamespaceAndPath(BottledWisdom.MOD_ID, "xp"), Codec.INT);

    @Override
    public int get(BlockEntity blockEntity) {
        Integer xp = blockEntity.getAttached(XP);
        return xp == null ? 0 : xp;
    }

    @Override
    public void set(BlockEntity blockEntity, int xp) {
        if (xp <= 0) {
            blockEntity.removeAttached(XP);
        } else {
            blockEntity.setAttached(XP, xp);
        }
        blockEntity.setChanged();
    }

    @Override
    public int get(Entity entity) {
        Integer xp = entity.getAttached(XP);
        return xp == null ? 0 : xp;
    }

    @Override
    public void set(Entity entity, int xp) {
        if (xp <= 0) {
            entity.removeAttached(XP);
        } else {
            entity.setAttached(XP, xp);
        }
    }
}
