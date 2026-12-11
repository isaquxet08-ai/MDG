package com.example.fission.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 权限棒（物理认证）。对着任意方块右键，随机输出认证结果。
 * 服务端执行返回成功，客户端返回 sidedSuccess 以播放挥臂动画。
 */
public class AccessRodItem extends Item {

    public AccessRodItem(Item.Properties props) {
        super(props.stacksTo(1).durability(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();

        if (!level.isClientSide && player != null) {
            // 随机认证结果（50/50）
            boolean granted = level.getRandom().nextBoolean();
            if (granted) {
                player.displayClientMessage(
                        Component.translatable("chat.fission.access_granted")
                                .withStyle(ChatFormatting.GREEN),
                        false);
            } else {
                player.displayClientMessage(
                        Component.translatable("chat.fission.access_denied")
                                .withStyle(ChatFormatting.RED),
                        false);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
