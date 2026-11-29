package pl.mroczneswieta.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import pl.mroczneswieta.MroczneSwieta;

public final class ModSounds {
    public static final SoundEvent BELLS = register("bells");
    public static final SoundEvent KRAMPUS_AMBIENT = register("krampus_ambient");
    public static final SoundEvent KRAMPUS_HURT = register("krampus_hurt");
    public static final SoundEvent PRESENT_SCARE = register("present_scare");

    private static SoundEvent register(String name) {
        Identifier id = MroczneSwieta.id(name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
        // wywolanie wymusza zaladowanie klasy
    }

    private ModSounds() {}
}
