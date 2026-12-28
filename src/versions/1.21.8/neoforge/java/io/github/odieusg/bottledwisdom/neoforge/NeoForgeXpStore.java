package io.github.odieusg.bottledwisdom.neoforge;

import com.mojang.serialization.Codec;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.XpStore;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.lang.reflect.Method;
import java.util.function.Supplier;

/** Stored XP saved with the block or entity through NeoForge's data attachments. */
public final class NeoForgeXpStore implements XpStore {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BottledWisdom.MOD_ID);
    public static final Supplier<AttachmentType<Integer>> XP = TYPES.register("xp", NeoForgeXpStore::xpType);

    // This jar covers 1.21.5 to 1.21.8. NeoForge for 1.21.6 and later saves attachments through a
    // MapCodec; NeoForge for 1.21.5 only has the older Codec method, so that one is looked up at runtime.
    @SuppressWarnings("unchecked")
    private static AttachmentType<Integer> xpType() {
        AttachmentType.Builder<Integer> builder = AttachmentType.builder(() -> 0);
        try {
            return builder.serialize(Codec.INT.fieldOf("value")).build();
        } catch (NoSuchMethodError newMethodMissing) {
            try {
                Method serialize = AttachmentType.Builder.class.getMethod("serialize", Codec.class);
                return ((AttachmentType.Builder<Integer>) serialize.invoke(builder, Codec.INT)).build();
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("This NeoForge version has no supported way to save stored XP.", exception);
            }
        }
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    @Override
    public int get(BlockEntity blockEntity) {
        return blockEntity.hasData(XP) ? blockEntity.getData(XP) : 0;
    }

    @Override
    public void set(BlockEntity blockEntity, int xp) {
        if (xp <= 0) {
            blockEntity.removeData(XP);
        } else {
            blockEntity.setData(XP, xp);
        }
        blockEntity.setChanged();
    }

    @Override
    public int get(Entity entity) {
        return entity.hasData(XP) ? entity.getData(XP) : 0;
    }

    @Override
    public void set(Entity entity, int xp) {
        if (xp <= 0) {
            entity.removeData(XP);
        } else {
            entity.setData(XP, xp);
        }
    }
}
