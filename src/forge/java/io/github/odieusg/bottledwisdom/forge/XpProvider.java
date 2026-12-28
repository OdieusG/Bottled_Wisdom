package io.github.odieusg.bottledwisdom.forge;

import io.github.odieusg.bottledwisdom.compat.Compat;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

/** Saves a container block's stored XP with the block. */
public final class XpProvider implements ICapabilitySerializable<CompoundTag> {
    private final XpHolder holder = new XpHolder();
    private final LazyOptional<XpHolder> optional = LazyOptional.of(() -> holder);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return XpHolder.CAPABILITY.orEmpty(capability, optional);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("value", holder.xp);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        holder.xp = Compat.getInt(tag, "value", 0);
    }
}
