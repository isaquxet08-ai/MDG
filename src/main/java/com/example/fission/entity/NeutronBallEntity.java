package com.example.fission.entity;

import com.example.fission.physics.NeutronSplit;
import com.example.fission.physics.NeutronLimits;
import com.example.fission.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * M1 中子球投掷物实体。
 *
 * 【实机 bug 修复】
 *  bug2「重启后带代数的中子球变普通球」根因有两处，本类同时修：
 *   (a) 客户端不同步：generation 用 SynchedEntityData 同步，生成时即随出生包下发；
 *   (b) 存档不落盘：addAdditionalSaveData / readAdditionalSaveData 双向读写 NBT。
 *
 * 注：因为 generation 放进 SynchedEntityData，原版出生包 getAddEntityPacket()
 * 会自动携带其初值，无需再自定义 spawn packet（避免手写包在 1.20.5+ 签名变动导致崩溃）。
 */
public class NeutronBallEntity extends ThrowableItemProjectile {

    /** 中子代数（分裂次数），0 = 源中子。用数据序列化器自动同步到客户端。 */
    private static final EntityDataAccessor<Integer> DATA_GENERATION =
            SynchedEntityData.defineId(NeutronBallEntity.class, EntityDataSerializers.INT);

    private int bounceCount = 0;

    // ---- 构造函数 ----
    // 构造器第一参数必须是精确泛型 EntityType<NeutronBallEntity>，
    // 才能匹配 EntityType.Builder.of(EntityType.EntityFactory<T>, ...) 的工厂签名
    public NeutronBallEntity(EntityType<NeutronBallEntity> type, Level level) {
        super(type, level);
    }

    /** 由玩家/发射器生成：显式带代数，确保出生包同步正确。 */
    public NeutronBallEntity(Level level, LivingEntity shooter, int generation) {
        super(ModEntities.NEUTRON_BALL.get(), level);
        this.setOwner(shooter);
        this.setGeneration(generation);
    }

    public NeutronBallEntity(Level level, double x, double y, double z, int generation) {
        super(ModEntities.NEUTRON_BALL.get(), level);
        this.setPos(x, y, z);
        this.setGeneration(generation);
    }

    // ---- 同步数据定义 ----
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GENERATION, 0);
    }

    public int getGeneration() {
        return this.entityData.get(DATA_GENERATION);
    }

    public void setGeneration(int generation) {
        this.entityData.set(DATA_GENERATION, Math.max(0, generation));
    }

    // ==================== BUG2 核心修复：NBT 持久化 ====================
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Generation", this.getGeneration());
        tag.putInt("BounceCount", this.bounceCount);
        tag.putInt("LifeTicks", this.tickCount);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // 缺 key 时 getInt 返回 0，天然兼容旧存档（老球=0代=普通球）
        this.setGeneration(tag.getInt("Generation"));
        this.bounceCount = tag.getInt("BounceCount");
        this.tickCount = tag.getInt("LifeTicks");
    }

    // ---- 投掷物物品（渲染 sprite 来源） ----
    // MC 1.21：ThrowableItemProjectile 的抽象方法为 protected abstract Item getDefaultItem()
    // 【渲染修复】原版雪球用 ThrownItemRenderer 渲染 getItem() 的物品 sprite。
    // 之前返回 AIR 导致"画空气"不可见；改为返回雪球物品，完全复用原版雪球外观。
    // 中子球命中后直接 discard()，不走掉落物逻辑，所以不会刷雪球。
    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    // ---- 命中：弹起 + 分裂 ----
    @Override
    protected void onHit(HitResult result) {
        // 仅在服务端处理分裂逻辑（canSpawn 需要 ServerLevel）
        if (this.level() instanceof ServerLevel server) {
            // 超上限直接清除，不分裂（M1 全局上限）
            if (!NeutronLimits.canSpawn(server)) {
                this.discard();
                return;
            }
            Vec3 impact = result.getLocation();
            NeutronSplit.onNeutronHit(server, this, impact, this.getGeneration(), this.bounceCount);
        }
        this.discard();
    }

    /** 由分裂逻辑回写弹跳次数（同样进 NBT）。 */
    public void setBounceCount(int n) {
        this.bounceCount = n;
    }

    public int getBounceCount() {
        return this.bounceCount;
    }

    // ---- 生命周期：低代数衰减 + 硬上限 ----
    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel server) {
            NeutronLimits.tick(server, this);
        }
    }
}
