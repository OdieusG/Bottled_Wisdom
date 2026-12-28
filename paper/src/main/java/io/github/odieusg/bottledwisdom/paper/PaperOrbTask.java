package io.github.odieusg.bottledwisdom.paper;

import io.github.odieusg.bottledwisdom.core.XpMath;
import io.github.odieusg.bottledwisdom.core.XpSettings;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Containers soak up XP orbs. Runs every tick and checks each orb every
 * orb_check_interval ticks, so chests and barrels never need to tick themselves.
 */
public final class PaperOrbTask implements Runnable {
    private final PaperXp xp;
    private long tick;

    public PaperOrbTask(PaperXp xp) {
        this.xp = xp;
    }

    private record Target(double distanceSq, Block block, Entity entity) {
    }

    @Override
    public void run() {
        XpSettings settings = xp.settings();
        tick++;
        if (!settings.enabled() || !settings.containersSoakOrbs() || tick % settings.orbCheckInterval() != 0) {
            return;
        }
        int range = settings.orbPickupRange();
        if (range <= 0) {
            return;
        }
        for (World world : xp.server().getWorlds()) {
            for (ExperienceOrb orb : world.getEntitiesByClass(ExperienceOrb.class)) {
                if (orb.isValid()) {
                    soak(world, orb, range, settings);
                }
            }
        }
    }

    private void soak(World world, ExperienceOrb orb, int range, XpSettings settings) {
        double rangeSq = (double) range * range;
        Location at = orb.getLocation();
        double playerSq = nearestPlayerSq(world, at, rangeSq);
        String goesTo = settings.orbGoesTo();
        if ("player_first".equals(goesTo) && playerSq <= rangeSq) {
            return;
        }
        double limitSq = "closest".equals(goesTo) ? Math.min(rangeSq, playerSq) : rangeSq;
        List<Target> targets = findTargets(world, orb, at, range, limitSq);
        if (targets.isEmpty()) {
            return;
        }
        int total = orb.getExperience() * Math.max(1, orb.getCount());
        int left = total;
        int cap = settings.maxStoredPerBlock();
        PaperXpStore store = xp.store();
        for (Target target : targets) {
            if (left <= 0) {
                break;
            }
            int stored = target.block != null ? store.get(target.block) : store.get(target.entity);
            int take = Math.min(left, XpMath.room(stored, cap));
            if (take <= 0) {
                continue;
            }
            if (target.block != null) {
                store.set(target.block, stored + take);
            } else {
                store.set(target.entity, stored + take);
            }
            left -= take;
        }
        if (left == total) {
            return;
        }
        if (left > 0) {
            orb.setCount(1);
            orb.setExperience(left);
        } else {
            orb.remove();
        }
    }

    private static double nearestPlayerSq(World world, Location at, double rangeSq) {
        double best = Double.MAX_VALUE;
        for (Player player : world.getPlayers()) {
            if (player.getGameMode() == GameMode.SPECTATOR) {
                continue;
            }
            double distance = player.getLocation().distanceSquared(at);
            if (distance <= rangeSq && distance < best) {
                best = distance;
            }
        }
        return best;
    }

    private List<Target> findTargets(World world, ExperienceOrb orb, Location at, int range, double limitSq) {
        List<Target> targets = new ArrayList<>();
        int minChunkX = (at.getBlockX() - range) >> 4;
        int maxChunkX = (at.getBlockX() + range) >> 4;
        int minChunkZ = (at.getBlockZ() - range) >> 4;
        int maxChunkZ = (at.getBlockZ() + range) >> 4;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!world.isChunkLoaded(chunkX, chunkZ)) {
                    continue;
                }
                Chunk chunk = world.getChunkAt(chunkX, chunkZ);
                for (BlockState state : chunk.getTileEntities(false)) {
                    Block block = state.getBlock();
                    double distance = block.getLocation().add(0.5, 0.5, 0.5).distanceSquared(at);
                    if (distance <= limitSq && xp.canStore(block)) {
                        targets.add(new Target(distance, block, null));
                    }
                }
            }
        }
        for (Entity entity : orb.getNearbyEntities(range, range, range)) {
            double distance = entity.getLocation().distanceSquared(at);
            if (distance <= limitSq && xp.canStore(entity)) {
                targets.add(new Target(distance, null, entity));
            }
        }
        targets.sort(Comparator.comparingDouble(Target::distanceSq));
        return targets;
    }
}
