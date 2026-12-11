package com.example.fission.item;

import com.example.fission.entity.NeutronBallEntity;
import com.example.fission.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 便携 EMP（SCP 基金会特化版）。
 * 右键释放电磁脉冲：清除 15 格内所有中子球、生成电火花粒子圈、信标激活音效占位，
 * 冷却 5 秒（100 tick），消耗 1 点耐久，聊天栏提示。
 */
public class PortableEmpItem extends Item {

    /** EMP 作用半径（格）。 */
    private static final double RADIUS = 15.0;
    /** 冷却 tick：5 秒 = 100 tick。 */
    private static final int COOLDOWN_TICKS = 100;

    public PortableEmpItem(Item.Properties props) {
        super(props.stacksTo(1).durability(100));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel server) {
            // 1) 清除 15 格内所有中子球（模拟被 EMP 击毁）
            AABB area = AABB.ofSize(player.position(), RADIUS * 2, RADIUS * 2, RADIUS * 2);
            var orbs = server.getEntitiesOfClass(NeutronBallEntity.class, area);
            int destroyed = orbs.size();
            for (NeutronBallEntity orb : orbs) {
                orb.discard();
            }

            // 2) 玩家周围生成一圈电火花粒子
            Vec3 center = player.position();
            for (int i = 0; i < 32; i++) {
                double angle = (Math.PI * 2 * i) / 32;
                double r = 2.0;
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        center.x + Math.cos(angle) * r,
                        center.y + 0.5,
                        center.z + Math.sin(angle) * r,
                        2, 0.0, 0.0, 0.0, 0.05);
            }

            // 3) 信标激活音效作为占位
            server.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6f, 1.0f);

            // 4) 聊天栏提示
            player.displayClientMessage(
                    Component.translatable("chat.fission.emp_released", destroyed)
                            .withStyle(ChatFormatting.AQUA),
                    false);

            // 5) 消耗 1 点耐久
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }

        // 6) 冷却 5 秒
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }
}
