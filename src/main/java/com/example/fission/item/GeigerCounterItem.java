package com.example.fission.item;

import com.example.fission.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 盖革计数器（辐射检测）。
 * 玩家拿在手中时每 tick 检测 10 格内是否有铀-235方块；
 * 有则每 20 tick（1 秒）播放石按钮哒哒声，并在 ActionBar 显示绿色辐射提示；
 * 没有则清空 ActionBar。
 */
public class GeigerCounterItem extends Item {

    /** 检测半径（格）。 */
    private static final int RADIUS = 10;
    /** 哒哒声间隔：20 tick = 1 秒。 */
    private static final long CLICK_INTERVAL = 20L;

    public GeigerCounterItem(Item.Properties props) {
        super(props.stacksTo(1).durability(300));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        // 只有玩家、且物品在手中（主手/副手选中）时才检测
        if (!(entity instanceof Player player) || !isSelected) {
            return;
        }

        // 客户端负责检测与表现（ActionBar / 音效纯客户端），避免服务端每 tick 重复扫描
        if (level.isClientSide) {
            boolean detected = scanForUranium(level, player.blockPosition());
            if (detected) {
                player.displayClientMessage(
                        Component.translatable("chat.fission.radiation_high")
                                .withStyle(ChatFormatting.GREEN),
                        true); // true = ActionBar
                if (level.getGameTime() % CLICK_INTERVAL == 0) {
                    level.playSound(player, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.5f, 1.0f);
                }
            } else {
                // 无辐射：发送空 ActionBar 清屏
                player.displayClientMessage(Component.literal(""), true);
            }
        }
    }

    /** 遍历玩家周围 RADIUS 格立方体，检测铀-235方块。 */
    private boolean scanForUranium(Level level, BlockPos center) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(ModBlocks.URANIUM_235_BLOCK.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
