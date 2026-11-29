package pl.mroczneswieta.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import pl.mroczneswieta.entity.KrampusEntity;
import pl.mroczneswieta.registry.ModEntities;
import pl.mroczneswieta.registry.ModItems;
import pl.mroczneswieta.registry.ModSounds;

/**
 * Przeklety prezent. Prawy klik = ryzyko:
 * 40% - zasadzka Krampusa, 60% - laski cukrowe i weglo.
 */
public class CursedPresentBlock extends Block {
    public static final MapCodec<CursedPresentBlock> CODEC = createCodec(CursedPresentBlock::new);

    public CursedPresentBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        Random random = world.getRandom();
        world.removeBlock(pos, false);

        if (random.nextFloat() < 0.4f) {
            KrampusEntity krampus = ModEntities.KRAMPUS.spawn(serverWorld, pos, SpawnReason.TRIGGERED);
            if (krampus != null) {
                krampus.setTarget(player);
            }
            serverWorld.playSound(null, pos, ModSounds.PRESENT_SCARE, SoundCategory.HOSTILE, 1.6f, 1.0f);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160, 0));
        } else {
            dropStack(world, pos, new ItemStack(ModItems.CURSED_CANDY_CANE, 1 + random.nextInt(3)));
            if (random.nextFloat() < 0.5f) {
                dropStack(world, pos, new ItemStack(Items.COAL, 1 + random.nextInt(2)));
            }
            serverWorld.playSound(null, pos, ModSounds.BELLS, SoundCategory.BLOCKS, 1.0f, 1.0f);
        }
        return ActionResult.SUCCESS;
    }
}
