package io.github.odieusg.odiecraft.xp;

import io.github.odieusg.odiecraft.core.XpSettings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Decides which blocks and entities can store XP. */
public final class XpTargets {
    private XpTargets() {
    }

    public static boolean isFurnace(BlockEntity blockEntity) {
        return blockEntity instanceof AbstractFurnaceBlockEntity;
    }

    /** Any container block that isn't excluded. Furnaces count when furnace storage is on. */
    public static boolean canStore(BlockEntity blockEntity) {
        if (!OdieCraftRuntime.ready() || blockEntity == null) {
            return false;
        }
        XpSettings settings = OdieCraftRuntime.settings();
        if (!settings.enabled() || !(blockEntity instanceof Container)) {
            return false;
        }
        String id = BuiltInRegistries.BLOCK.getKey(blockEntity.getBlockState().getBlock()).toString();
        return !settings.isExcluded(id);
    }

    public static boolean canStore(Entity entity) {
        if (!OdieCraftRuntime.ready() || !(entity instanceof ContainerEntity)) {
            return false;
        }
        XpSettings settings = OdieCraftRuntime.settings();
        if (!settings.enabled() || !settings.containerEntities()) {
            return false;
        }
        return !settings.isExcluded(EntityType.getKey(entity.getType()).toString());
    }
}
