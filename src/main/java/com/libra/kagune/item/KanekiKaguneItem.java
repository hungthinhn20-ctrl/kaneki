package com.libra.kagune.item;

import com.libra.kagune.KaguneState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class KanekiKaguneItem extends Item {
    public KanekiKaguneItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        if (!KaguneState.isActive(user.getUuid())) {
            user.sendMessage(Text.literal("§7Bấm phím §cR §7để kích hoạt Kagune trước!"), true);
            return ActionResult.FAIL;
        }

        // Lướt nhanh theo hướng nhìn
        Vec3d look = user.getRotationVector();
        user.addVelocity(look.x * 1.45, 0.25, look.z * 1.45);
       // user.velocityModified = true;;

        // Quét mục tiêu hình nón phía trước
        Box hitBox = user.getBoundingBox().expand(4.0).offset(look.multiply(2.2));
        List<LivingEntity> targets = world.getEntitiesByClass(
            LivingEntity.class,
            hitBox,
            e -> e != user && e.isAlive()
        );

        ServerWorld serverWorld = (ServerWorld) world;
        for (LivingEntity target : targets) {
            target.damage(serverWorld, world.getDamageSources().playerAttack(user), 10.0f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 0));
            target.addVelocity(look.x * 1.0, 0.4, look.z * 1.0);
        }

        // Hiệu ứng vệt chém Rinkaku đỏ thẫm
        serverWorld.spawnParticles(
            ParticleTypes.CRIMSON_SPORE,
            user.getX() + look.x * 1.5, user.getY() + 1.1, user.getZ() + look.z * 1.5,
            45, 1.0, 0.5, 1.0, 0.1
        );
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0f, 0.6f);

        user.getItemCooldownManager().set(stack, 30);
        return ActionResult.SUCCESS;
    }
}
