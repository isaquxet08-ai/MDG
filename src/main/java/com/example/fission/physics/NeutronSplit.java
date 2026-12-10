package com.example.fission.physics;

import com.example.fission.entity.NeutronBallEntity;
import com.example.fission.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * M1 中子裂变物理：命中燃料 → 弹起 5~6 格 → 分裂 2 个 → ±30° → 代数+1。
 * 纯 Java 计算，无原生库。
 */
public final class NeutronSplit {
    private NeutronSplit() {}

    public static final int SPLIT_COUNT = 2;
    public static final float SPLIT_ANGLE_DEG = 30f;
    /** 弹起格数范围（报告：5~6 格）。 */
    public static final double BOUNCE_MIN = 5.0;
    public static final double BOUNCE_MAX = 6.0;

    /**
     * 中子命中处理。
     * 命中 fission:uranium_235_block 才会分裂；撞其他方块只消失。
     */
    public static void onNeutronHit(ServerLevel level, NeutronBallEntity ball,
                                    Vec3 impact, int generation, int bounceCount) {
        boolean hitFuel = isFuel(level, ball, impact);

        if (!hitFuel) {
            // 非燃料：不分裂（中子被吸收/消失）
            return;
        }

        // 已达上限：不分裂（由 onHit 前置检查，这里再兜底）
        if (!NeutronLimits.canSpawn(level)) {
            return;
        }

        int nextGen = generation + 1;
        double angle = Math.toRadians(SPLIT_ANGLE_DEG);

        for (int i = 0; i < SPLIT_COUNT; i++) {
            double sign = (i == 0) ? 1.0 : -1.0;
            double speed = BOUNCE_MIN + level.random.nextDouble() * (BOUNCE_MAX - BOUNCE_MIN);
            // 以原位速度方向为基准，水平偏转 ±30°，向上拾起弹跳分量
            Vec3 base = ball.getDeltaMovement().normalize();
            double vx = base.x * Math.cos(angle) - base.z * Math.sin(angle) * sign;
            double vz = base.x * Math.sin(angle) * sign + base.z * Math.cos(angle);
            double vy = Math.abs(base.y) + speed * 0.35;

            NeutronBallEntity child =
                    new NeutronBallEntity(level, impact.x, impact.y + 0.1, impact.z, nextGen);
            child.setBounceCount(bounceCount + 1);
            child.setDeltaMovement(new Vec3(vx, vy, vz).normalize().scale(speed));
            level.addFreshEntity(child);
        }
    }

    /**
     * 真正检测命中方块是否为可裂变燃料 fission:uranium_235_block。
     * 命中点位于方块表面，沿入射方向回退一点回落到被撞方块内再判定。
     */
    private static boolean isFuel(ServerLevel level, NeutronBallEntity ball, Vec3 impact) {
        Vec3 motion = ball.getDeltaMovement();
        Vec3 probe = motion.lengthSqr() > 1e-8
                ? impact.subtract(motion.normalize().scale(0.3))
                : impact;
        BlockPos bp = BlockPos.containing(probe);
        return level.getBlockState(bp).is(ModBlocks.URANIUM_235_BLOCK.get());
    }
}
