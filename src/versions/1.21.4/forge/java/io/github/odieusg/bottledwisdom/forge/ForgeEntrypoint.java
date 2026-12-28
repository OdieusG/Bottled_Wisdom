package io.github.odieusg.bottledwisdom.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.bottledwisdom.BottledWisdomCommands;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.XpInteractions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for Forge's older event bus (Minecraft 1.21.5 and earlier). */
@Mod(BottledWisdom.MOD_ID)
public final class ForgeEntrypoint {
    private static final ResourceLocation XP_KEY = ResourceLocation.fromNamespaceAndPath(BottledWisdom.MOD_ID, "xp");

    public ForgeEntrypoint() {
        ConfigManager config = ForgeCommon.init();
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                BottledWisdomCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, (AttachCapabilitiesEvent<BlockEntity> event) -> {
            if (event.getObject() instanceof Container) {
                event.addCapability(XP_KEY, new XpProvider());
            }
        });
        // A vanilla client sends an item use right after a fill; refuse it so the new bottle isn't drunk.
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getEntity() instanceof ServerPlayer player && XpInteractions.blocksItemUse(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level
                    && XpInteractions.useBlock(player, level, event.getHand(), event.getPos())) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel
                    && XpInteractions.useEntity(player, event.getHand(), event.getTarget())) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
    }
}
