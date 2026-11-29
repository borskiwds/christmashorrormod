package pl.mroczneswieta.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;
import pl.mroczneswieta.registry.ModSounds;

/** Slodka, ale ma swoja cene: przyspiesza, lecz zaciemnia swiat. */
public class CursedCandyCaneItem extends Item {
    public CursedCandyCaneItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (!world.isClient()) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 1));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
            world.playSound(null, user.getBlockPos(), ModSounds.BELLS, SoundCategory.PLAYERS, 0.8f, 0.7f);
        }
        return result;
    }
}
