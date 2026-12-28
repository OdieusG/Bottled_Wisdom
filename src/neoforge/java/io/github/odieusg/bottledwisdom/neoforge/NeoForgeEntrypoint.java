package io.github.odieusg.bottledwisdom.neoforge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.bottledwisdom.BuildInfo;
import io.github.odieusg.bottledwisdom.BottledWisdomCommands;
import io.github.odieusg.bottledwisdom.BottledWisdomCommon;
import io.github.odieusg.bottledwisdom.core.ConfigManager;
import io.github.odieusg.bottledwisdom.core.BottledWisdom;
import io.github.odieusg.bottledwisdom.xp.BottledWisdomRuntime;
import io.github.odieusg.bottledwisdom.xp.XpInteractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(BottledWisdom.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint(IEventBus modBus) {
        BottledWisdomCommon.logStartup(LogUtils.getLogger()::info, "NeoForge", BuildInfo.MINECRAFT_VERSION);
        ConfigManager config = new ConfigManager(FMLPaths.CONFIGDIR.get().resolve(BottledWisdom.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(BottledWisdom.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        NeoForgeXpStore.register(modBus);
        BottledWisdomRuntime.init(config, new NeoForgeXpStore());

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                BottledWisdomCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level
                    && XpInteractions.useBlock(player, level, event.getHand(), event.getPos())) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
        // A vanilla client sends an item use right after a fill; refuse it so the new bottle isn't drunk.
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getEntity() instanceof ServerPlayer player && XpInteractions.blocksItemUse(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel
                    && XpInteractions.useEntity(player, event.getHand(), event.getTarget())) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        });
    }
}
