package com.example.fission.registry;

import com.example.fission.FissionMod;
import com.example.fission.entity.NeutronBallEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 实体类型注册。NeoForge 1.21：用通用 DeferredRegister + ENTITY_TYPE。 */
public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, FissionMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<NeutronBallEntity>> NEUTRON_BALL =
            ENTITIES.register("neutron_ball", () ->
                    EntityType.Builder.<NeutronBallEntity>of(
                                    (EntityType<NeutronBallEntity> type, net.minecraft.world.level.Level level) ->
                                            new NeutronBallEntity(type, level),
                                    MobCategory.MISC)
                            .sized(0.25f, 0.25f)
                            .clientTrackingRange(8)
                            .updateInterval(1)
                            // MC 1.21 的 build(String) 需要合法注册名做 datafixer choice type 查询；
                            // 传 null 会在 ResourceLocation.tryParse 处 NPE。
                            .build(FissionMod.MODID + ":neutron_ball"));
}
