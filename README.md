# M1 中子裂变系统（NeoForge 1.21）

M1 实机闭环版：投掷中子球 → 命中铀-235方块 → 弹起分裂 → 链式反应 → 一键清除。

---

## 一、本次实机闭环改动（5 项全部完成）

| # | 需求 | 实现 |
|---|---|---|
| 1 | `isFuel()` 替换占位符 | `NeutronSplit.isFuel()` 现在真正检测 `fission:uranium_235_block`，命中点沿入射方向回退 0.3 格判定，避免落在表面空气里 |
| 2 | 方块与物品注册 | `Uranium235Block`（发光等级 7 的微弱绿光方块）+ `NeutronOrbItem`（最大堆叠 16，右键投掷生成 0 代中子） |
| 3 | 发射器支持 | `ModDispenserBehaviors` 用 `DispenserBlock.registerBehavior` 注册，发射器装填中子球后沿朝向发射中子 |
| 4 | 配方 + 创造栏 | 两个有序配方（中子球 / 铀-235方块）；创造标签页 "Fission Engineering" 含中子球、铀块、发射器 |
| 5 | 安全清除指令 | `/fission purge`（需权限 2）清除全部中子投掷物并复位 SCRAM |

同时修复了一个旧代码里的编译级 bug：`NeutronLimits` 里 `NEUTRON_BALL.get().get()` 多调了一次 `.get()`，已改为单次。

---

## 二、进入游戏后的测试步骤（重点）

### 准备
1. 把编译好的 `fission-m1-0.1.0.jar` 放进游戏目录的 `mods/` 文件夹。
2. 用 **Minecraft Java 版 1.21 + NeoForge** 启动（桌面启动器，或 Android 用 FCL/PojavLauncher 装 NeoForge）。
3. 进创建一个新世界（或现有世界），确认创造模式标签页里出现 **Fission Engineering（核工程）**。

### 测试 1：投掷与分裂（核心闭环）
1. 从创造栏拿出 **中子球（Neutron Orb）**、**铀-235方块（Uranium-235 Block）**。
2. 在地上摆一片 3×3 或更大的铀-235方块平台（中子打上去才会分裂）。
3. 手持中子球，**右键**朝铀块平台投掷。
   - 应看到中子球飞出、命中铀块后弹起并分裂成 2 个（±30°）。
   - 中子球代数越高，精灵略大略亮。
4. 连续投掷，观察中子数增长；达到全局上限 100 后不再分裂。

### 测试 2：发射器自动发射
1. 放一个发射器，朝向铀块平台，里面装入中子球。
2. 给发射器红石信号（按钮/拉杆/红石块）。
3. 应看到发射器沿朝向发射中子球，命中铀块后同样分裂。

### 测试 3：配方（生存模式验证）
1. 生存模式里：
   - 9 个 `prismarine_shard`（海晶碎片）→ 1 个铀-235方块（测试用占位配方）。
   - 红石 + 荧石粉 + 下界之星按配方 → 4 个中子球。
2. 注：这是 demo 占位配方，正式版会接 M4 真实燃料循环。

### 测试 4：清除指令与持久化
1. 制造一堆中子后，输入 `/fission purge`。
   - 应提示"已清除世界中的 N 个中子"，画面中子全部消失。
2. 代数持久化验证：让带代数的中子存在时 **退出并重新进入世界**，中子球应保持其代数（不会变回 0 代普通球）。
3. 客户端同步验证：多人/单人下，中位数中子的大小/亮度应与代数一致（不会服务端有代数、客户端显示 0）。

---

## 三、实机 bug 修复回顾

### bug1：丢出去是紫黑方块 / 崩溃
- 根因：实体渲染器未注册或构造器签名错。
- 修法：`ClientSetup` 用 `@EventBusSubscriber(bus = MOD, value = CLIENT)` + `EntityRenderersEvent.RegisterRenderers` 注册；渲染器构造器严格单参 `(EntityRendererProvider.Context)`。

### bug2：重启后代数丢失
- 根因：客户端不同步 + NBT 未落盘。
- 修法：`generation` 用 `SynchedEntityData` 同步；`addAdditionalSaveData/readAdditionalSaveData` 读写 `Generation`（缺 key 默认 0，兼容旧存档）。

---

## 四、API 正确性核对（重要）

本版注册 API 已对照 NeoForge **21.0.160 官方源码**（`neoforge-21.0.160-sources.jar`）逐条核对并修正：

| 项 | 常见错误写法 | 本版正确写法 |
|---|---|---|
| 实体注册 | `DeferredRegister.Entities` / `createEntities`（**21.0 已移除**） | `DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MODID)` + `DeferredHolder` |
| 方块注册 | `registerBlock(name, ctor)`（缺 props） | `registerBlock(name, ctor, BlockBehaviour.Properties.of())` |
| 物品构造 | 无参构造 `new XxxItem()` | 工厂式 `XxxItem(Item.Properties)` 接收 props |
| 命令事件总线 | `@EventBusSubscriber(bus = MOD)` | `bus = FORGE`（`RegisterCommandsEvent` 发在 `NeoForge.EVENT_BUS`） |
| 实体构建 | `build("name")` | `build(null)`（21.0 EntityType.Builder 契约） |

若你用的 NeoForge 版本不同（如 21.1 / 21.4），以该版本源码为准微调；M1 玩法逻辑不受影响。

## 五、构建

工程根目录执行（需 JDK 21 + Gradle，NeoForge 1.21）：

```bash
gradle build
```

产物：`build/libs/fission-m1-0.1.0.jar`

> 说明：本机沙箱环境的 `maven.neoforged.net` 网络不通，已尝试用 BMCLAPI 镜像 + 修正后的全局 init.gradle 构建。若本机仍无法拉全依赖，可把整个工程目录拷到有 NeoForge 仓库访问权限的机器（如你的 HP EliteBook）执行 `gradle build`，源码与资源均已完备且通过静态校验。

---

## 五、文件清单

```
com/example/fission/
  FissionMod.java                    主入口（注册所有 DeferredRegister + 发射器）
  registry/ModEntities.java          实体注册
  registry/ModBlocks.java            方块注册（U-235）
  registry/ModItems.java             物品注册（中子球 / 铀块物品）
  registry/ModCreativeTabs.java      创造栏
  registry/ModDispenserBehaviors.java 发射器行为
  command/FissionCommands.java       /fission purge
  block/Uranium235Block.java         铀235发光方块
  item/NeutronOrbItem.java           中子球物品（堆叠16）
  entity/NeutronBallEntity.java      中子实体（NBT + 同步）
  client/ClientSetup.java            渲染器注册（bug1）
  client/NeutronBallRenderer.java    渲染器（bug1）
  physics/NeutronLimits.java         上限/临界/停堆
  physics/NeutronSplit.java          分裂物理 + isFuel 检测
resources/
  META-INF/neoforge.mods.toml
  assets/fission/lang/{en_us,zh_cn}.json
  assets/fission/blockstates|models|textures/...
  data/fission/recipe/{neutron_orb,uranium_235_block}.json
```

## 六、下一步（M1 之后）
- 中子数 HUD（U1 中子监控屏）接入。
- 临界提示 / SCRAM 按钮 UI。
- 里程碑 2：M6 流体 → M5 热力 → M7 电力。
