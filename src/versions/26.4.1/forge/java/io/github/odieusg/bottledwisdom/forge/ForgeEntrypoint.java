package io.github.odieusg.bottledwisdom.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.bottledwisdom.BottledWisdomCommands;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.XpInteractions;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for Forge's newer event bus (Minecraft 1.21.6 and later). */
@Mod(BottledWisdom.MOD_ID)
public final class ForgeEntrypoint {
    private static final Identifier XP_KEY = Identifier.fromNamespaceAndPath(BottledWisdom.MOD_ID, "xp");

    public ForgeEntrypoint() {
        ConfigManager config = ForgeCommon.init();
        RegisterCommandsEvent.BUS.addListener(event ->
                BottledWisdomCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
        AttachCapabilitiesEvent.BlockEntities.BUS.addListener(event -> {
            // Read through the base class: some Forge builds lack the BlockEntities-typed getObject().
            Object target = ((AttachCapabilitiesEvent) event).getObject();
            if (target instanceof Container) {
                event.addCapability(XP_KEY, new XpProvider());
            }
        });
        // A vanilla client sends an item use right after a fill; refuse it so the new bottle isn't drunk.
        PlayerInteractEvent.RightClickItem.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && XpInteractions.blocksItemUse(player)) {
                event.setCancellationResult(InteractionResult.FAIL);
                return true;
            }
            return false;
        });
        // Returning true cancels the click, so the container doesn't open.
        PlayerInteractEvent.RightClickBlock.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level
                    && XpInteractions.useBlock(player, level, event.getHand(), event.getPos())) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                return true;
            }
            return false;
        });
        // This Forge has no plain entity-click event, only the one with the clicked spot.
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel
                    && XpInteractions.useEntity(player, event.getHand(), event.getTarget())) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                return true;
            }
            return false;
        });
    }
}
