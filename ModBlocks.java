package pl.mroczneswieta.registry;

import java.util.function.Function;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import pl.mroczneswieta.MroczneSwieta;
import pl.mroczneswieta.block.CursedPresentBlock;

public final class ModBlocks {
    public static final Block CURSED_PRESENT = register(
            "cursed_present",
            CursedPresentBlock::new,
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.RED)
                    .strength(0.8f)
                    .sounds(BlockSoundGroup.WOOL)
                    .pistonBehavior(PistonBehavior.DESTROY));

    private static Block register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, MroczneSwieta.id(name));
        return Registry.register(Registries.BLOCK, key, factory.apply(settings.registryKey(key)));
    }

    public static void register() {
        // wywolanie wymusza zaladowanie klasy
    }

    private ModBlocks() {}
}
