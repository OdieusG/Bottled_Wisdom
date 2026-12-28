package io.github.odieusg.bottledwisdom.xp;

import io.github.odieusg.bottledwisdom.core.XpMath;
import io.github.odieusg.bottledwisdom.core.XpSettings;
import io.github.odieusg.bottledwisdom.mixin.ExperienceOrbAccessor;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Containers soak up XP orbs. The orbs do the looking, every orb_check_interval ticks,
 * so chests and barrels never need to tick themselves.
 */
public final class XpOrbs {
    private XpOrbs() {
    }

    private record Target(double distanceSq, BlockEntity blockEntity, Entity entity) {
    }

    public static void tick(ExperienceOrb orb) {
        if (!(orb.level() instanceof ServerLevel level) || orb.isRemoved() || !BottledWisdomRuntime.ready()) {
            return;
        }
        XpSettings settings = BottledWisdomRuntime.settings();
        if (!settings.enabled() || !settings.containersSoakOrbs()
                || orb.tickCount % settings.orbCheckInterval() != 0) {
            return;
        }
        int range = settings.orbPickupRange();
        if (range <= 0) {
            return;
        }
        double rangeSq = (double) range * range;
        Vec3 at = orb.position();
        double playerSq = nearestPlayerSq(level, at, rangeSq);
        String goesTo = settings.orbGoesTo();
        if ("player_first".equals(goesTo) && playerSq <= rangeSq) {
            return;
        }
        // "closest": a container only wins when it is nearer than every player in range.
        double limitSq = "closest".equals(goesTo) ? Math.min(rangeSq, playerSq) : rangeSq;

        List<Target> targets = findTargets(level, at, range, limitSq);
        if (targets.isEmpty()) {
            return;
        }
        int total = orb.getValue() * Math.max(1, ((ExperienceOrbAccessor) orb).bottledwisdom$getCount());
        int left = total;
        int cap = settings.maxStoredPerBlock();
        XpStore store = BottledWisdomRuntime.store();
        for (Target target : targets) {
            if (left <= 0) {
                break;
            }
            int stored = target.blockEntity != null ? store.get(target.blockEntity) : store.get(target.entity);
            int take = Math.min(left, XpMath.room(stored, cap));
            if (take <= 0) {
                continue;
            }
            if (target.blockEntity != null) {
                store.set(target.blockEntity, stored + take);
            } else {
                store.set(target.entity, stored + take);
            }
            left -= take;
        }
        if (left == total) {
            return;
        }
        orb.discard();
        if (left > 0) {
            ExperienceOrb.award(level, at, left);
        }
    }

    private static double nearestPlayerSq(ServerLevel level, Vec3 at, double rangeSq) {
        double best = Double.MAX_VALUE;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            double distance = player.position().distanceToSqr(at);
            if (distance <= rangeSq && distance < best) {
                best = distance;
            }
        }
        return best;
    }

    private static List<Target> findTargets(ServerLevel level, Vec3 at, int range, double limitSq) {
        List<Target> targets = new ArrayList<>();
        int minChunkX = SectionPos.blockToSectionCoord(at.x - range);
        int maxChunkX = SectionPos.blockToSectionCoord(at.x + range);
        int minChunkZ = SectionPos.blockToSectionCoord(at.z - range);
        int maxChunkZ = SectionPos.blockToSectionCoord(at.z + range);
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    double distance = Vec3.atCenterOf(blockEntity.getBlockPos()).distanceToSqr(at);
                    if (distance <= limitSq && XpTargets.canStore(blockEntity)) {
                        targets.add(new Target(distance, blockEntity, null));
                    }
                }
            }
        }
        AABB box = new AABB(at.x - range, at.y - range, at.z - range, at.x + range, at.y + range, at.z + range);
        for (Entity entity : level.getEntities((Entity) null, box, XpTargets::canStore)) {
            double distance = entity.position().distanceToSqr(at);
            if (distance <= limitSq) {
                targets.add(new Target(distance, null, entity));
            }
        }
        targets.sort(Comparator.comparingDouble(Target::distanceSq));
        return targets;
    }
}
