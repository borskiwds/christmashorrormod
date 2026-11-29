package pl.mroczneswieta.registry;

import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import pl.mroczneswieta.MroczneSwieta;
import pl.mroczneswieta.item.CursedCandyCaneItem;

public final class ModItems {
    public static final Item CURSED_CANDY_CANE = register(
            "cursed_candy_cane",
            CursedCandyCaneItem::new,
            new Item.Settings().food(new FoodComponent.Builder()
                    .nutrition(3)
                    .saturationModifier(0.4f)
                    .alwaysEdible()
                    .build()));

    public static final Item KRAMPUS_ROD = register(
            "krampus_rod",
            Item::new,
            new Item.Settings().sword(ToolMaterial.IRON, 4.0f, -2.0f));

    public static final Item CURSED_PRESENT = register(
            "cursed_present",
            settings -> new BlockItem(ModBlocks.CURSED_PRESENT, settings),
            new Item.Settings().useBlockPrefixedTranslationKey());

    public static final RegistryKey<ItemGroup> GROUP_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, MroczneSwieta.id("main"));

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, MroczneSwieta.id(name));
        return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, GROUP_KEY, FabricItemGroup.builder()
                .icon(() -> new ItemStack(CURSED_CANDY_CANE))
                .displayName(Text.translatable("itemGroup.mroczne_swieta"))
                .entries((context, entries) -> {
                    entries.add(CURSED_PRESENT);
                    entries.add(CURSED_CANDY_CANE);
                    entries.add(KRAMPUS_ROD);
                })
                .build());
    }

    private ModItems() {}
}
