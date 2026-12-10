package com.example.fission.item;

import com.example.fission.entity.NeutronBallEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * M1 中子球物品：右键投掷生成一个 0 代 NeutronBallEntity。
 * 最大堆叠 16。发射器可装填并发射（见 ModDispenserBehaviors）。
 */
public class NeutronOrbItem extends Item {

    public NeutronOrbItem(Item.Properties props) {
        super(props.stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel server) {
            NeutronBallEntity orb = new NeutronBallEntity(server, player, 0);
            var look = player.getLookAngle();
            orb.shoot(look.x, look.y, look.z, 1.2f, 0.2f);
            server.addFreshEntity(orb);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5f, 1.0f);
        }

        if (!player.isCreative()) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.getCooldowns().addCooldown(this, 4);
        return InteractionResultHolder.success(stack);
    }
}
