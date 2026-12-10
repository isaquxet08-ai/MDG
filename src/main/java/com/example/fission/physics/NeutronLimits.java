package com.example.fission.physics;

import com.example.fission.entity.NeutronBallEntity;
import net.minecraft.server.level.ServerLevel;

/**
 * M1 全局中子管理：上限、临界阈值、停堆清除、衰减。
 * 纯服务端逻辑，默认上限 100（可用配置覆盖）。
 */
public final class NeutronLimits {
    private NeutronLimits() {}

    public static final int DEFAULT_MAX_NEUTRONS = 100;
    /** 低于该代数视为衰减消失（报告：低于临界阈值衰减）。 */
    public static final int DECAY_GENERATION = 8;
    /** 中子自然寿命（tick），到期清除。 */
    public static final int MAX_LIFE_TICKS = 400;

    private static volatile int maxNeutrons = DEFAULT_MAX_NEUTRONS;
    private static boolean scrammed = false;

    public static void setMaxNeutrons(int n) {
        maxNeutrons = Math.max(1, n);
    }

    public static int maxNeutrons() {
        return maxNeutrons;
    }

    /** 统计当前世界中存活的中子数。 */
    public static int count(ServerLevel level) {
        return level.getEntities(
                com.example.fission.registry.ModEntities.NEUTRON_BALL.get(),
                e -> true).size();
    }

    /** 是否还能生成新中子（未停堆 且 未超上限）。 */
    public static boolean canSpawn(ServerLevel level) {
        return !scrammed && count(level) < maxNeutrons;
    }

    /** SCRAM：停堆并清除全部中子（报告：达上限/停堆清除全部中子）。 */
    public static void scram(ServerLevel level) {
        scrammed = true;
        clearAll(level);
    }

    public static void resetScram() {
        scrammed = false;
    }

    public static boolean isScrammed() {
        return scrammed;
    }

    public static void clearAll(ServerLevel level) {
        level.getEntities(
                com.example.fission.registry.ModEntities.NEUTRON_BALL.get(),
                e -> true).forEach(NeutronBallEntity::discard);
    }

    /** 每个中子的生命周期检查：超寿命或停堆时清除。 */
    public static void tick(ServerLevel level, NeutronBallEntity ball) {
        if (scrammed || ball.tickCount > MAX_LIFE_TICKS || ball.getGeneration() > DECAY_GENERATION) {
            ball.discard();
        }
    }
}
