package com.example.fission.registry;

import com.example.fission.entity.NeutronBallEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

/**
 * M1 发射器支持：原版发射器装填 NeutronOrbItem 后，
 * 沿朝向生成 0 代 NeutronBallEntity（带初速）。
 * 在 common setup 阶段注册（见 FissionMod）。
 */
public final class ModDispenserBehaviors {
    private ModDispenserBehaviors() {}

    public static void register() {
        DispenserBlock.registerBehavior(ModItems.NEUTRON_ORB.get(),
                new DefaultDispenseItemBehavior() {
                    @Override
                    protected ItemStack execute(BlockSource source, ItemStack stack) {
                        Level level = source.level();
                        Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
                        Vec3 center = Vec3.atCenterOf(source.pos());

                        // 从发射器口偏出一格生成，避免立刻撞到自身方块
                        double sx = center.x + facing.getStepX() * 0.85;
                        double sy = center.y + facing.getStepY() * 0.85 + 0.15;
                        double sz = center.z + facing.getStepZ() * 0.85;

                        if (level instanceof ServerLevel server) {
                            NeutronBallEntity orb = new NeutronBallEntity(server, sx, sy, sz, 0);
                            orb.setDeltaMovement(
                                    facing.getStepX() * 1.1,
                                    facing.getStepY() * 1.1 + 0.15,
                                    facing.getStepZ() * 1.1);
                            server.addFreshEntity(orb);
                        }

                        stack.shrink(1);
                        return stack;
                    }
                });
    }
}
