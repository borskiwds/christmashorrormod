package pl.mroczneswieta.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;
import pl.mroczneswieta.MroczneSwieta;
import pl.mroczneswieta.entity.KrampusEntity;

public final class ModEntities {
    public static final EntityType<KrampusEntity> KRAMPUS = register(
            "krampus",
            EntityType.Builder.create(KrampusEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .maxTrackingRange(8)
                    .makeFireImmune());

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, MroczneSwieta.id(name));
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(KRAMPUS, KrampusEntity.createKrampusAttributes());

        SpawnRestriction.register(
                KRAMPUS,
                SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                HostileEntity::canSpawnInDark);

        // Naturalne spawny tylko w sniezno-lodowych biomach (w nocy / ciemnosci)
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(
                        BiomeKeys.SNOWY_PLAINS,
                        BiomeKeys.SNOWY_TAIGA,
                        BiomeKeys.SNOWY_SLOPES,
                        BiomeKeys.GROVE,
                        BiomeKeys.ICE_SPIKES),
                SpawnGroup.MONSTER,
                KRAMPUS,
                6, 1, 1);
    }

    private ModEntities() {}
}
