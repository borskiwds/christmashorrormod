package pl.mroczneswieta.event;

import java.util.Set;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import pl.mroczneswieta.entity.KrampusEntity;
import pl.mroczneswieta.registry.ModEntities;
import pl.mroczneswieta.registry.ModSounds;

/**
 * Nocny klimat: w sniezych biomach co ~10 s jest szansa na dzwonki za plecami
 * gracza, a rzadziej - na pojawienie sie Krampusa w oddali.
 */
public final class HorrorAtmosphere {
    private static final Set<RegistryKey<Biome>> SNOWY = Set.of(
            BiomeKeys.SNOWY_PLAINS, BiomeKeys.SNOWY_TAIGA, BiomeKeys.SNOWY_SLOPES,
            BiomeKeys.GROVE, BiomeKeys.ICE_SPIKES, BiomeKeys.FROZEN_PEAKS,
            BiomeKeys.JAGGED_PEAKS, BiomeKeys.FROZEN_RIVER, BiomeKeys.SNOWY_BEACH,
            BiomeKeys.FROZEN_OCEAN, BiomeKeys.DEEP_FROZEN_OCEAN);

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(HorrorAtmosphere::tickWorld);

        // Trafienie Krampusa = spowolnienie + ciemnosc
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!blocked && entity instanceof PlayerEntity player && source.getAttacker() instanceof KrampusEntity) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
            }
        });
    }

    private static void tickWorld(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 200L != 0L) {
            return;
        }
        long timeOfDay = world.getTimeOfDay() % 24000L;
        if (timeOfDay < 13000L || timeOfDay > 23000L) {
            return;
        }

        Random random = world.getRandom();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || !isSnowy(world, player.getBlockPos())) {
                continue;
            }
            float roll = random.nextFloat();
            if (roll < 0.25f) {
                ringBells(world, player, random);
            } else if (roll < 0.30f) {
                ambush(world, player, random);
            }
        }
    }

    private static boolean isSnowy(ServerWorld world, BlockPos pos) {
        RegistryEntry<Biome> biome = world.getBiome(pos);
        return biome.getKey().map(SNOWY::contains).orElse(false);
    }

    private static BlockPos ringAround(BlockPos center, Random random, int minDist, int maxDist) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        int dist = minDist + random.nextInt(maxDist - minDist + 1);
        return center.add((int) (Math.cos(angle) * dist), 0, (int) (Math.sin(angle) * dist));
    }

    private static void ringBells(ServerWorld world, ServerPlayerEntity player, Random random) {
        BlockPos pos = ringAround(player.getBlockPos(), random, 14, 26);
        float pitch = 0.75f + random.nextFloat() * 0.3f;
        world.playSound(null, pos, ModSounds.BELLS, SoundCategory.AMBIENT, 2.0f, pitch);
    }

    private static void ambush(ServerWorld world, ServerPlayerEntity player, Random random) {
        // Maks. jeden Krampus w poblizu - zeby nie zrobic z tego tlumu
        boolean alreadyNear = !world.getEntitiesByType(
                ModEntities.KRAMPUS, player.getBoundingBox().expand(64.0), e -> true).isEmpty();
        if (alreadyNear) {
            return;
        }

        BlockPos around = ringAround(player.getBlockPos(), random, 24, 32);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, around.getX(), around.getZ());
        BlockPos spawnPos = new BlockPos(around.getX(), y, around.getZ());

        KrampusEntity krampus = ModEntities.KRAMPUS.spawn(world, spawnPos, SpawnReason.EVENT);
        if (krampus != null) {
            krampus.setTarget(player);
            player.sendMessage(Text.translatable("message.mroczne_swieta.krampus_comes").formatted(Formatting.DARK_RED), true);
        }
    }

    private HorrorAtmosphere() {}
}
