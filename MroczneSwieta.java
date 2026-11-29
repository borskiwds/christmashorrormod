package pl.mroczneswieta;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.mroczneswieta.event.HorrorAtmosphere;
import pl.mroczneswieta.registry.ModBlocks;
import pl.mroczneswieta.registry.ModEntities;
import pl.mroczneswieta.registry.ModItems;
import pl.mroczneswieta.registry.ModSounds;

public class MroczneSwieta implements ModInitializer {
    public static final String MOD_ID = "mroczne_swieta";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Kolejnosc ma znaczenie: dzwieki -> bloki -> przedmioty -> moby
        ModSounds.register();
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        HorrorAtmosphere.register();
        LOGGER.info("Mroczne Swieta zaladowane. Nie otwieraj prezentow.");
    }
}
