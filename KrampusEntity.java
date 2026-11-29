package pl.mroczneswieta.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;
import pl.mroczneswieta.registry.ModSounds;

/** Krampus: wiekszy, wytrzymalszy, odporny na ogien. Baza: zombie (AI + model). */
public class KrampusEntity extends ZombieEntity {
    public KrampusEntity(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createKrampusAttributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.MAX_HEALTH, 50.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.FOLLOW_RANGE, 40.0)
                .add(EntityAttributes.SCALE, 1.2);
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.KRAMPUS_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.KRAMPUS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.KRAMPUS_HURT;
    }
}
