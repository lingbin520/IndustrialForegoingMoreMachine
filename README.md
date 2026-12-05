# Industrial Foregoing More Machine

[![Build](https://github.com/lingbin520/IndustrialForegoingMoreMachine/actions/workflows/build.yml/badge.svg)](https://github.com/lingbin520/IndustrialForegoingMoreMachine/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> Minecraft **1.21.1** · **NeoForge 21.1.268** · 工业先锋（Industrial Foregoing）**1.21-3.6.40** 的附属模组工程

这是一个已经在 IDEA 里可以直接打开、编译、运行的完整模组项目骨架。里面除了一套标准的注册表结构，还附带一台能实际工作的示例机器（**工业熔炉**），你可以照着它继续加自己的机器。

---

## 1. 版本一览

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Minecraft | 1.21.1 | |
| NeoForge | 21.1.268 | `gradle.properties` 里的 `neo_version` |
| ModDevGradle（MDG） | 2.0.149 | 官方推荐的 NeoForge 构建插件 |
| Gradle | 9.2.1 | 自带 wrapper，不用自己装 |
| Java | 21 | 必须 |
| Industrial Foregoing | 1.21-3.6.40 | 硬依赖 |
| Titanium | 1.21-4.0.57 | IF 的库模组，硬依赖 |
| Parchment 映射 | 2024.11.17 | 让 IDEA 里的参数名可读 |
| JEI（仅开发环境） | 19.76.1.484 | 游戏内查配方 |
| Jade（仅开发环境） | 15.10.6+neoforge | 准星指向方块时显示信息 |
| Jade Addons（仅开发环境） | 6.1.2+neoforge | 给 Jade 补充更多信息 |

模组自身信息：

| 项 | 值 | 想改的话改哪里 |
| --- | --- | --- |
| modId | `ifmoremachine` | `gradle.properties` → `mod_id`、`MoreMachine.MOD_ID` |
| 显示名 | Industrial Foregoing More Machine | `gradle.properties` → `mod_name` |
| 版本 | 0.1.0 | `gradle.properties` → `mod_version` |
| 包名 | `com.ifmore.machine` | `gradle.properties` → `mod_group_id` + IDEA 重构 |
| 作者 / 协议 | BingNan / MIT | `gradle.properties`、`LICENSE` |

> 如果你更希望 modId 就是全名，把 `mod_id` 改成 `industrialforegoingmoremachine` 即可（记得同时改 `MOD_ID`、`assets/`、`data/` 下的目录名和 lang key，见第 10 节）。

---

## 2. 目录结构

```
IndustrialForegoingMoreMachine/
├─ build.gradle                     # 构建脚本：依赖、运行配置、资源处理
├─ settings.gradle                  # 插件仓库 + 项目名
├─ gradle.properties                # 版本号、模组信息（最常改的配置文件）
├─ gradlew / gradlew.bat            # Gradle wrapper
├─ src/main/templates/META-INF/neoforge.mods.toml   # 模组元数据模板（构建时填充）
├─ src/main/java/com/ifmore/machine/
│  ├─ MoreMachine.java              # 主类：注册表挂载 + 能力注册 + 配置注册
│  ├─ Config.java                   # 通用配置（机器耗电 / 速度）
│  ├─ registry/
│  │  ├─ MMBlocks.java              # 方块注册
│  │  ├─ MMItems.java               # 物品注册
│  │  ├─ MMBlockEntities.java       # 方块实体类型注册
│  │  ├─ MMMenus.java               # 菜单（GUI 容器）注册
│  │  └─ MMCreativeTabs.java        # 创造模式物品栏
│  ├─ machine/
│  │  ├─ IndustrialFurnaceBlock.java        # 方块：ticker、右键开界面、掉落
│  │  ├─ IndustrialFurnaceBlockEntity.java  # 机器逻辑：耗电、烧炼、存档、能力
│  │  └─ IndustrialFurnaceMenu.java         # 槽位 + 数据同步
│  ├─ generator/                    # 小型低端火力发电机（3x3x3 多方块）
│  │  ├─ LowCombustionStructure.java        # 结构校验（形状 + 端口数量）
│  │  ├─ LowCombustionControllerBlockEntity.java  # 发电逻辑、燃料、数据同步
│  │  ├─ LowCombustionControllerBlock.java  # 控制器方块（带 FACING）
│  │  ├─ LowCombustionPortBlockEntity.java  # 三种端口共用的缓存/能力
│  │  ├─ LowCombustion*PortBlock.java       # 能量 / 物品 / 流体端口方块
│  │  ├─ LowCombustionCasingBlock.java      # 外壳
│  │  ├─ LowCombustionCoreBlock.java        # 核心
│  │  ├─ LowCombustionFuels.java            # 物品/流体燃料表
│  │  ├─ LowCombustionMenu.java             # 界面容器
│  │  └─ client/LowCombustionScreen.java    # 仿工业先锋风格的界面
│  ├─ command/MMCommands.java       # 调试命令 /ifmoremachine selftest
│  └─ client/
│     ├─ MMClient.java              # 客户端事件（只注册界面）
│     └─ IndustrialFurnaceScreen.java       # 无贴图自绘界面
└─ src/main/resources/
   ├─ assets/ifmoremachine/...      # 模型、方块状态、贴图、语言文件
   ├─ data/ifmoremachine/...        # 配方、战利品表
   ├─ data/minecraft/tags/block/... # 挖掘标签
   ├─ icon.png                      # 模组图标
   └─ pack.mcmeta
```

---

## 3. 在 IDEA 里打开

1. **File → Open**，选择 `D:\MineCraftMod\IndustrialForegoingMoreMachine` 这个文件夹（不要用 "Import Project"）。
2. 右下角会提示 Gradle 同步，等它跑完。第一次会下载 NeoForge / Minecraft，约 1～2 GB，视网速 5～20 分钟。
3. 确认 JDK：
   - `File → Project Structure → Project`：SDK 选 **21**；
   - `Settings → Build, Execution, Deployment → Build Tools → Gradle`：**Gradle JVM** 也选 **21**。
4. 同步完成后，右上角运行配置里会出现 **runClient**、**runServer**、**runData**（由 MDG 自动生成），直接点 runClient 就能进游戏调试。

> 如果 IDEA 提示 "Gradle JDK 不匹配"，就是第 3 步没设成 21。

---

## 4. 常用命令

在项目根目录打开终端：

| 命令 | 作用 |
| --- | --- |
| `gradlew build` | 编译 + 打包，产物在 `build/libs/ifmoremachine-0.1.0.jar` |
| `gradlew runClient` | 启动带模组的客户端（调试用） |
| `gradlew runClient -PquickPlayWorld=<存档名>` | 直接进入指定单人存档（调试界面/机器用） |
| `gradlew runServer` | 启动专用服务器（`--nogui`） |
| `gradlew runData` | 运行数据生成（如果你以后加了 datagen 才会生成文件） |
| `gradlew --stop` | 停掉后台 Gradle 进程 |
| `gradlew clean` | 清掉 `build/` 目录 |

> Windows 上用 `gradlew.bat`，IDEA 的终端里直接 `gradlew` 也行。

---

## 5. 示例机器：工业熔炉

| 项目 | 数值（可在 `config/ifmoremachine-common.toml` 改） |
| --- | --- |
| 能量缓存 | 100,000 FE |
| 最大输入 | 1,000 FE/t |
| 工作时耗电 | 40 FE/t |
| 烧炼时间 | 100 tick（原版熔炉 200 tick） |

行为：

- 只烧**原版熔炼配方**（`minecraft:smelting`），所以兼容所有“可烧炼”的物品，包括其它模组注册的熔炼配方。
- 电从任何一面输入（NeoForge Energy / FE 能力），工业先锋的发电机、能量线可以直接接。
- 输入槽可以被漏斗 / 工业先锋的物品管道填入；输出槽可以被抽出。
- 右键打开自带界面：能量条 + 进度条 + 两个槽位，界面是代码自绘的，**没有外部贴图依赖**。
- 机器被破坏时会把里面的物品掉出来。

合成配方（`src/main/resources/data/ifmoremachine/recipe/industrial_furnace.json`）：

```
铁锭 铁锭 铁锭
铁锭 机器框架 铁锭
铁锭 红石块 铁锭
```

> “机器框架”用的是标签 `industrialforegoing:machine_frame/pity`（简陋机器框架），
> 这样整合包替换框架材质/等级时配方也不会坏。想换成更高级的框架，把 JSON 里的 `tag` 改成
> `industrialforegoing:machine_frame/simple` / `_advanced` / `_supreme` 即可。

---

## 6. 多方块结构：小型低端火力发电机

3×3×3 的火力发电机。控制器放在**中间层的正面**，放置时正面朝向你，机器朝你的反方向延伸。

```
第 3 层（上）      第 2 层（中）            第 1 层（下）
外壳 外壳 外壳      外壳  外壳  外壳         外壳 外壳 外壳
外壳 外壳 外壳      外壳  核心  外壳         外壳 外壳 外壳
外壳 外壳 外壳      外壳  外壳  控制器        外壳 外壳 外壳
```

规则（控制器每 20 tick 自动重新校验一次，右键也会立即校验）：

- 除“核心 + 控制器”外，其余都是**外壳**；任意一格外壳都可以换成端口。
- 三种端口**每种最多一个**，其中**能量输出口必须正好一个**，否则结构不成立。
- 校验会自动尝试四个水平方向，所以控制器放在结构的哪一面都能识别，不受方块朝向影响。
- **结构不成形也能右键打开控制器**，界面会显示“结构不完整”，机器不工作。
- 控制器**不能插插件**，界面里也没有机器槽位。

### 外观与纹理连接

![机器外观](docs/blocks.png)

- 配色参考工业先锋的发电机：深灰金属底 + 一条横向压条 + 深色边框细节。
- **外壳纹理是无缝的**（边缘没有逐方块描边），所以相邻外壳之间、外壳和控制器 / 端口之间纹理是连续的，整台机器看起来像一块完整的金属外壳。
- 控制器的侧面和顶面直接用外壳纹理，和四周外壳无缝衔接；只有正面有控制面板。
- 三种端口用中心图案区分：能量口红橙色闪电、物品口棕色木箱、流体口蓝色液罐。

### 界面

- 槽位直接使用原版 18×18 槽位贴图（`minecraft:container/slot`），和原版箱子 / 熔炉界面完全一致。
- 浅灰面板 + 深色边框 + 居中标题，面板配色取自工业先锋的 GUI 贴图（底色 `#ADADAD`、边框 `#373737`）。
- 左侧两条竖条：红色是能量缓存，青绿色是当前燃料的燃烧进度。风格对齐工业先锋的液柱条：灰色斜面外框、内凹深色槽、圆柱高光 + 1px 横向条纹。

![液柱条样式](docs/bars.png)
- 右侧显示：发电 250 FE/t、能量 x / 10000 FE、状态（燃烧中 / 待机 / 结构不完整）、剩余燃烧秒数。
- 底部是玩家背包，机器本身没有物品槽。

### 端口界面与物品描述

- **低端物品输入口**：右键打开，4 格按 2×2 居中摆放（每格 64 个），直接放煤炭等燃料。
- **低端流体输入口**：右键打开，中间是放大的 4 B 液罐（渲染流体动态贴图 + 液位刻度线），右侧一个放桶的格子。放岩浆桶会把流体倒进罐子、**空桶返还到槽里**。界面里不写文字，**流体名称和容量在鼠标悬停到罐子上时显示**。

![端口布局示意](docs/port-layout.png)
- 端口的具体参数**不在界面里显示**，统一写在物品描述（tooltip）里：
  - 能量口：`缓存 10,000 FE · 每 tick 输出 256 FE`
  - 物品口：`缓存 4 格 × 64 个物品 · 在这里放入燃料`
  - 流体口：`缓存 4 B（4,000 mB） · 在这里放入装有流体的桶`

### JEI 多方块预览与燃料发电数据

装 JEI 后，把鼠标放在控制器（或外壳 / 核心 / 任意端口）上按 `U`，可以看到“小型低端火力发电机”的结构页：

- 上方按第 1/2/3 层画出 3×3 的摆放图案；
- 下方列出需要的方块，并标注数量区间（外壳 22–24、核心 1、控制器 1、能量口 1、物品口 0–1、流体口 0–1）；
- 鼠标指到方块上会显示“最少几个、最多几个”。

同一个用途页里还有**每种燃料的发电数据**（催化剂只挂在控制器上；物品口 / 流体口是多方块通用方块，不挂这台机器的燃料页）：

- 输入图标（物品或 100 mB 流体）；
- **燃烧时间（秒）**、**发电量 250 FE/t**、**总发电量（FE）**；
- 数据由燃料在原版熔炉里的燃烧时间直接换算，共约 250 条（所有可燃物品 + 岩浆 + 生物燃料）。

### 端口参数

| 方块 | 缓存 | 说明 |
| --- | --- | --- |
| 低端能量输出口 | 10,000 FE | 每 tick 向相邻方块输出 256 FE |
| 低端物品输入口 | 4 格 × 64 个 | 控制器从这里取燃料 |
| 低端流体输入口 | 4,000 mB（4 B） | 控制器从这里抽燃料 |

### 发电

- 额定 **250 FE/t**，发出的电先进能量端口缓存（**会一直发到端口缓存满 10,000 FE**），再由端口往外送。
- **缓存满了以后仍然继续烧燃料，只是不再发电**（不会停机）。
- 换算规则：**燃料在原版熔炉里每能烧 1 个物品，本发电机就烧 1 秒（20 tick）**，即 `发电机 tick = 熔炉 tick / 10`。
  - 例：煤 1600 tick = 8 个物品 → 烧 **8 秒**，总发电 40,000 FE；木板 300 tick → 1.5 秒。
- **熔岩桶这类带合成返还物的燃料，会把空桶还回物品口**。
- 流体每 100 mB 结算一次：岩浆（一桶 = 100 个物品）→ 100 mB 烧 **10 秒**；生物燃料（一桶 = 400 个物品）→ 100 mB 烧 **40 秒**。
- **缓存满了以后仍然继续烧燃料，只是不再发电**（不会停机）。

### 命令

游戏内（需要 OP）：

```
/ifmoremachine build      # 在你面前搭一台完整发电机，并让你看向控制器（测试界面用）
/ifmoremachine selftest   # 在出生点上空跑一遍逻辑自测
```

`selftest` 依次验证：结构成形 → 界面成形标记 → 烧煤发电 → 界面能量同步 → 敲掉外壳后失效 → 放回后恢复 → 重复能量端口被拒绝 → 流体版成形 → 烧岩浆发电。结果同时写进服务器日志和聊天栏。

### 配方

6 个方块都是有序合成，中间那格统一用 `industrialforegoing:machine_frame/pity` 标签（简陋机器框架）：

| 方块 | 图案（从上到下） |
| --- | --- |
| 外壳 | 铁锭 铁锭 铁锭 / 铁锭 框架 铁锭 / 平滑石头台阶 ×3 |
| 核心 | 铁栏杆 熔炉 铁栏杆 / 熔炉 框架 熔炉 / 铁栏杆 熔炉 铁栏杆 |
| 控制器 | 铁锭 铁块 铁锭 / 铁锭 框架 铁锭 / 平滑石头 ×3 |
| 能量输出口 | 石头 红石 石头 / 红石 框架 红石 / 石头 红石块 石头 |
| 物品输入口 | 石头 木桶 石头 / 木板 框架 木板 / 石头 木板 石头 |
| 流体输入口 | 石头 桶 石头 / 桶 框架 桶 / 石头 桶 石头 |

---

## 7. 照着做：再加一台机器

以“电力粉碎机”为例，需要动的文件：

1. **方块**：`MMBlocks` 加字段，`MMItems` 加 BlockItem。
2. **方块实体**：写一个继承 `BlockEntity` 的类，`MMBlockEntities` 里注册类型。
3. **菜单 + 界面**：`MMMenus` 注册 `MenuType`，`MMClient` 里 `event.register(...)` 绑定 `Screen`。
4. **能力**：在 `MoreMachine#registerCapabilities` 里给新方块实体注册 `ItemHandler` / `EnergyStorage` / `FluidHandler`。
5. **资源**（缺一个游戏里就会紫黑块或模型丢失）：
   - `assets/<modid>/blockstates/<名字>.json`
   - `assets/<modid>/models/block/<名字>.json`、`models/item/<名字>.json`
   - `assets/<modid>/textures/block/<名字>_*.png`
   - `assets/<modid>/lang/en_us.json`、`zh_cn.json`
   - `data/<modid>/loot_table/blocks/<名字>.json`（1.21 起是单数 `loot_table`，不是 `loot_tables`）
   - `data/<modid>/recipe/<名字>.json`（1.21 起是单数 `recipe`）
   - 需要挖掘等级就加 `data/minecraft/tags/block/mineable/pickaxe.json` 和 `needs_iron_tool.json`

---

## 8. 开发环境里的 JEI / Jade / Jade Addons

`runClient` 里已经自带这三个模组，方便查配方和看方块状态。**它们不会成为玩家安装本模组时的前置**：用的是 `localRuntime`，只影响开发运行，不写进 jar 的依赖，也不出现在发布的 POM 里。

| 模组 | 作用 | 版本 |
| --- | --- | --- |
| JEI | 右侧物品列表，`R` 查用途、`U` 查来源 | 19.76.1.484 |
| Jade | 准星指向方块/实体时显示信息 | 15.10.6+neoforge |
| Jade Addons | 给 Jade 增加更多方块/模组的信息 | 6.1.2+neoforge |

配置在 `build.gradle` 的 `dependencies` 里：

```groovy
localRuntime "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
localRuntime "maven.modrinth:jade:${jade_version}"
localRuntime "maven.modrinth:jade-addons-forge:${jade_addons_version}"
```

版本号在 `gradle.properties` 里，想升级直接改数字。

- 目前我们的「工业熔炉」在 Jade 里只显示方块名，**看不到内部能量/进度**——这需要给机器写一个 Jade provider（`@WailaPlugin` + `IBlockComponentProvider`），需要的话可以加。
- 想再加别的调试模组（EMI、TOP 等），照抄一行 `localRuntime` 即可；坐标用 CurseMaven（`curse.maven:项目名-项目ID:文件ID`）或 Modrinth Maven（`maven.modrinth:slug:版本`）。

---

## 9. 和工业先锋的联动

工业先锋的机器不是直接基于 NeoForge，而是基于它自己的库 **Titanium**：

- `com.hrznstudio.titanium.block.BasicBlock` / `RotatableBlock`：IF 的方块基类；
- `com.buuz135.industrial.block.IndustrialBlock`：IF 所有机器的方块基类；
- `com.buuz135.industrial.block.tile.IndustrialMachineTile`：IF 机器方块实体的基类（自带能量、流体罐、红石控制、升级插件槽）；
- `com.hrznstudio.titanium.tab.TitaniumTab`：IF 的创造模式物品栏分组（`ModuleCore.TAB_CORE` 就是“工业先锋”那一栏）。

**当前示例机器走的是“标准 NeoForge 能力”路线**，原因是这样最稳、最容易维护：IF 的发电机/管道本来就用 NeoForge 的 `EnergyStorage` 和 `IItemHandler` 能力，所以两边天然互通。等你把机器的逻辑跑通，再决定要不要换成 IF 的 `IndustrialMachineTile`（换过去可以白嫖 IF 的升级插件、红石控制和统一 GUI 风格，但需要对着 Titanium 源码写，学习曲线陡一些）。

想直接调用 IF 的 API 时可以这样开始：

```java
// 判断 IF 是否在场（软依赖写法）
if (ModList.get().isLoaded("industrialforegoing")) {
    // 例如：把物品加进 IF 的物品栏分组
    // ModuleCore.TAB_CORE.getTabList().add(MMItems.MY_ITEM.get());
}

// 注册 IF 的“可收割植物”扩展点（植物收割机用）
// IFRegistries.PLANT_RECOLLECTABLES_REGISTRY.register(...)
```

依赖坐标（已经配好，在 `build.gradle`）：

```groovy
implementation("com.buuz135:industrialforegoing:1.21-3.6.40") { transitive = false }
implementation("com.hrznstudio:titanium:1.21-4.0.57") { transitive = false }
```

`transitive = false` 是故意的：IF 的 POM 里挂了一堆“运行时才需要”的模组（Jade / Patchouli / Curios / Mekanism / FTB 系列），全拉下来又慢又容易版本冲突。想在开发环境里额外加载某个模组，用：

```groovy
localRuntime "curse.maven:jade-324717:5444008"
```

---

## 10. 关于代理（很重要）

`maven.neoforged.net` 在国内经常被 DNS 污染，直连会超时，所以这台机器上把代理写在了**用户级** Gradle 配置里：

```
C:\Users\<你的用户名>\.gradle\gradle.properties
```

内容：

```properties
systemProp.http.proxyHost=127.0.0.1
systemProp.http.proxyPort=7890
systemProp.https.proxyHost=127.0.0.1
systemProp.https.proxyPort=7890
```

- 之所以不写进项目，是因为项目里的代理会让 **GitHub Actions 等其它机器** 去连 `127.0.0.1:7890` 而失败；写用户级只影响这台机器。
- 如果你用 Clash / v2rayN 等，确认端口是 7890（不是的话改端口号）。
- 换电脑或不用代理时，删掉那 4 行，或者在自己项目里临时加 `--offline` 前先同步一次依赖。

---

## 11. 改名 / 换包名

想把 `ifmoremachine` 换成别的 ID，按顺序改：

1. `gradle.properties`：`mod_id`、`mod_group_id`、`mod_name`；
2. `MoreMachine.MOD_ID`；
3. IDEA 里 `Shift+F6` 重命名包 `com.ifmore.machine`（选 Rename package，勾选搜索引用）；
4. 资源目录：`src/main/resources/assets/ifmoremachine` → 新 ID；`data/ifmoremachine` → 新 ID；
5. 所有 JSON 里的 `ifmoremachine:` 命名空间前缀（用 IDEA 全局替换 `Ctrl+Shift+R`）；
6. `lang` 文件里的 key 前缀（`block.ifmoremachine.xxx`、`itemGroup.ifmoremachine`）。

改完 `gradlew build` 能过就没问题。

---

## 12. 发布到 CurseForge / Modrinth

1. `gradlew build`，拿到 `build/libs/ifmoremachine-0.1.0.jar`（不要传 `-sources` / `-dev` 结尾的 jar）；
2. 上传时把依赖写清楚：
   - **Industrial Foregoing**（必填依赖）
   - **Titanium**（必填依赖，因为 IF 需要它）
   - NeoForge 21.1.268+ / Minecraft 1.21.1
3. `neoforge.mods.toml` 里已经声明了这些依赖，玩家缺前置时游戏会直接提示。

---

## 13. 常见问题

**Q：Gradle 同步卡在 `createMinecraftArtifacts` / 下载超时？**
A：九成是代理没开或端口不对，检查第 10 节的代理说明；也可以在 IDEA 里 `File → Invalidate Caches` 后重试。

**Q：多方块结构搭好了，右键控制器还是提示“结构不完整”？**
A：检查三点：① 是不是 3×3×3 全满（27 块）；② 核心是否在中间层正中心、控制器是否在中间层正对核心的那一面；③ 能量输出口是不是**正好一个**（两个也会判定失败）。控制器每 20 tick 自动重新校验，改完等 1 秒再右键。

**Q：`runClient` 启动报 `NoSuchMethodError` / `ClassNotFoundException`？**
A：多半是 IF 或 Titanium 版本和游戏对不上。三者的对应关系：IF `1.21-3.6.x` ↔ Titanium `1.21-4.0.x` ↔ Minecraft `1.21.1`。

**Q：模组不显示 / 方块是紫黑块？**
A：检查 `assets/ifmoremachine` 路径拼写、`blockstates` 里的模型路径、`lang` 里有没有对应 key。客户端按 `F3+T` 重载资源。

**Q：游戏里机器不能通电？**
A：确认你的发电机输出的是 FE（NeoForge Energy），并且管道/线缆连接到了机器的任意一面；`getEnergyStorage` 的 `maxReceive` 不能是 0。

**Q：怎么调试机器逻辑？**
A：在 `IndustrialFurnaceBlockEntity#tick` 里打断点，用 `runClient` 启动（IDEA 的 Debug 模式），游戏会被挂起在断点处。

---

## 14. 这个工程已经验证过的事

在交付前，这套工程实际跑过下面这些检查（不是“理论上能跑”）：

| 检查 | 结果 |
| --- | --- |
| `gradlew build`（Java 21 + NeoForge 21.1.268 + MDG 2.0.149 + Gradle 9.2.1） | ✅ 通过，产物 `build/libs/ifmoremachine-0.1.0.jar` |
| 依赖解析：`com.buuz135:industrialforegoing:1.21-3.6.40` + `com.hrznstudio:titanium:1.21-4.0.57` | ✅ 从 `maven.blamejared.com` 正常下载并进入类路径 |
| `gradlew runData`（数据生成） | ✅ 模组列表里同时出现 Industrial Foregoing、Titanium 与本模组，配置文件正常生成 |
| `gradlew runServer`（专用服务器） | ✅ `Done (3.9s)!`，模组初始化无异常、无 mixin 冲突 |
| `gradlew runClient`（客户端） | ✅ 实际打开游戏并进入世界；JEI 加载 1895 个物品、Jade 收到服务器配置，客户端无崩溃 |
| 配方 / 战利品表 / 方块标签解析 | ✅ 服务器加载 **1476** 条配方（原 1470 + 新增 6 条），无解析错误 |
| 多方块结构逻辑（`/ifmoremachine selftest`） | ✅ 14 项全过：结构成形、界面成形标记、**能量端口充满 10,000 FE**、界面能量同步、**满电继续烧燃料**、**满电不再发电**、**熔岩桶返还空桶**、敲掉外壳失效、放回恢复、重复能量端口被拒、流体版成形、**流体口倒桶**、**流体口返还空桶**、烧岩浆发电 |
| 控制器界面（实机截图验证） | ✅ 显示发电 250 FE/t、输出 256 FE/t、能量、燃烧中、剩余时间 |
| 机器外观与纹理连接（实机截图验证） | ✅ 无缝外壳，相邻方块之间没有接缝；端口图案正常 |
| 界面槽位 | ✅ 改为原版 `container/slot` 贴图（编译通过，未重新截图） |
| JEI 插件注册 | ✅ 客户端日志出现 `ifmoremachine:jei_plugin`，燃料数据注册 **250 条**，无报错 |
| 6 个新方块的模型 / 贴图 / 方块状态 | ✅ 客户端资源加载无 `ifmoremachine` 相关报错 |
| `neoforge.mods.toml` 占位符替换、UTF-8、`icon.png`、`pack.mcmeta` | ✅ 均正确打进 jar |

> 控制器界面已经实机截图验证；**物品端口 / 流体端口的界面和 JEI 结构页还没有用鼠标实际点开过**（代码已编译、注册无报错）。如果打开后发现排版问题，把截图发我。

---

## 15. 建议的下一步

1. 把 `mod_authors`、`mod_description`、`mod_group_id` 换成你自己的信息；
2. 删掉示例机器或把它改造成你真正想要的第一台机器；
3. 给机器加配方类型（`RecipeType` + `RecipeSerializer`），而不是像示例这样直接读原版熔炼配方；
4. 想做得更“工业先锋”一点：研究 `IndustrialMachineTile` 和 `TitaniumTab`，把机器的 GUI 换成 Titanium 的 `IAssetProvider` 体系；
5. 提交到 Git 后，`.github/workflows/build.yml` 已经配好在 GitHub Actions 上自动构建（注意它跑在 GitHub 的机器上，不走本机代理）。

---

## 16. 开发教程：自己加方块 / 物品 / 机器 / 多方块 / 流体

> 这一节是给你后续开发用的速查手册。所有写法都能在本项目现有代码里找到完整实现，照着改名字即可。
> 加东西的套路永远是三步：**写类 → 注册 → 补资源**，少任何一步游戏里就会紫黑块、掉不出东西或者不显示名字。

### 16.1 加一个普通方块

**① 写方块类**（`src/main/java/com/ifmore/machine/block/MyBlock.java`）：

```java
package com.ifmore.machine.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

public class MyBlock extends Block {
    // 1.21 起所有方块都要提供 codec，简单方块用 simpleCodec 即可
    public static final MapCodec<MyBlock> CODEC = simpleCodec(MyBlock::new);

    public MyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
```

> 如果不需要自定义行为，其实可以直接注册 `new Block(...)`，不用写类。

**② 注册**（`registry/MMBlocks.java` + `registry/MMItems.java`）：

```java
public static final DeferredBlock<MyBlock> MY_BLOCK = BLOCKS.register("my_block",
        () -> new MyBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)));

// 对应物品（放在 MMItems 里）
public static final DeferredItem<BlockItem> MY_BLOCK_ITEM = ITEMS.register("my_block",
        () -> new BlockItem(MMBlocks.MY_BLOCK.get(), new Item.Properties()));
```

**③ 补资源**（缺一个都会出问题）：

| 文件 | 作用 |
| --- | --- |
| `assets/ifmoremachine/blockstates/my_block.json` | 方块状态 → 模型 |
| `assets/ifmoremachine/models/block/my_block.json` | 方块模型 |
| `assets/ifmoremachine/models/item/my_block.json` | 物品栏里的模型 |
| `assets/ifmoremachine/textures/block/my_block.png` | 16×16 贴图 |
| `data/ifmoremachine/loot_table/blocks/my_block.json` | 掉落物 |
| `assets/ifmoremachine/lang/en_us.json` / `zh_cn.json` | `block.ifmoremachine.my_block` |
| `data/minecraft/tags/block/mineable/pickaxe.json` | 镐子可挖（可选） |

`blockstates/my_block.json`：

```json
{ "variants": { "": { "model": "ifmoremachine:block/my_block" } } }
```

`models/block/my_block.json`：

```json
{
  "parent": "minecraft:block/cube_all",
  "textures": { "all": "ifmoremachine:block/my_block" }
}
```

`models/item/my_block.json`：

```json
{ "parent": "ifmoremachine:block/my_block" }
```

`loot_table/blocks/my_block.json`（1.21 起是**单数** `loot_table`）：

```json
{
  "type": "minecraft:block",
  "pools": [
    {
      "bonus_rolls": 0.0,
      "conditions": [{ "condition": "minecraft:survives_explosion" }],
      "entries": [{ "type": "minecraft:item", "name": "ifmoremachine:my_block" }],
      "rolls": 1.0
    }
  ],
  "random_sequence": "ifmoremachine:blocks/my_block"
}
```

---

### 16.2 加一个物品

**① 注册**（`registry/MMItems.java`）：

```java
// 普通物品
public static final DeferredItem<Item> MY_ITEM = ITEMS.register("my_item",
        () -> new Item(new Item.Properties()));

// 食物（1.21 用 saturationModifier）
public static final DeferredItem<Item> MY_FOOD = ITEMS.register("my_food",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(4)
                .saturationModifier(0.3F)
                .build())));
```

**② 模型**（`assets/ifmoremachine/models/item/my_item.json`）：

```json
{
  "parent": "minecraft:item/generated",
  "textures": { "layer0": "ifmoremachine:item/my_item" }
}
```

**③ 贴图 + 语言**：`textures/item/my_item.png`、`item.ifmoremachine.my_item`。

**④ 放进创造模式物品栏**：在 `MMCreativeTabs.MAIN` 的 `displayItems` 里 `output.accept(MMItems.MY_ITEM.get());`

---

### 16.3 加一台机器（方块 + 方块实体 + 界面）

完整范例就是本项目的 **工业熔炉**，建议直接复制这四个文件改名：

- `machine/IndustrialFurnaceBlock.java`
- `machine/IndustrialFurnaceBlockEntity.java`
- `machine/IndustrialFurnaceMenu.java`
- `client/IndustrialFurnaceScreen.java`

**① 方块**：继承 `BaseEntityBlock`，负责创建方块实体、注册 ticker、右键开界面：

```java
public class MyMachineBlock extends BaseEntityBlock {
    public static final MapCodec<MyMachineBlock> CODEC = simpleCodec(MyMachineBlock::new);

    public MyMachineBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MyMachineBlockEntity(pos, state);
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, MMBlockEntities.MY_MACHINE.get(), MyMachineBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof MyMachineBlockEntity machine) {
            player.openMenu(machine, pos);
        }
        return InteractionResult.CONSUME;
    }
}
```

**② 方块实体**：物品栏 + 能量 + 每 tick 逻辑 + 存档 + `MenuProvider`：

```java
public class MyMachineBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final EnergyStorage energy = new EnergyStorage(20_000, 512, 0, 0);
    private int progress;

    public MyMachineBlockEntity(BlockPos pos, BlockState state) {
        super(MMBlockEntities.MY_MACHINE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MyMachineBlockEntity be) {
        if (be.energy.getEnergyStored() >= 40) {
            be.energy.extractEnergy(40, false);
            be.progress++;
            be.setChanged();
        }
    }

    public ItemStackHandler getInventory() { return inventory; }
    public EnergyStorage getEnergy() { return energy; }

    @Override public Component getDisplayName() { return Component.translatable("block.ifmoremachine.my_machine"); }

    @Nullable @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new MyMachineMenu(id, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Energy", energy.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        energy.deserializeNBT(registries, tag.get("Energy"));
        progress = tag.getInt("Progress");
    }
}
```

**③ 注册方块实体类型**（`registry/MMBlockEntities.java`）：

```java
public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MyMachineBlockEntity>> MY_MACHINE =
        BLOCK_ENTITIES.register("my_machine", () -> BlockEntityType.Builder
                .of(MyMachineBlockEntity::new, MMBlocks.MY_MACHINE.get())
                .build(null));
```

**④ 注册能力**（`MoreMachine#registerCapabilities`），这样漏斗、管道、工业先锋的机器才能和它交互：

```java
event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MMBlockEntities.MY_MACHINE.get(),
        (be, side) -> be.getInventory());
event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MMBlockEntities.MY_MACHINE.get(),
        (be, side) -> be.getEnergy());
```

**⑤ 菜单 + 界面**：菜单继承 `AbstractContainerMenu`，用 `IMenuTypeExtension.create(...)` 注册；界面继承本项目封装的 `IfMachineScreen`，只需要实现 `renderContent`：

```java
public class MyMachineScreen extends IfMachineScreen<MyMachineMenu> {
    public MyMachineScreen(MyMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int x, int y, float partialTick, int mouseX, int mouseY) {
        renderCenteredTitle(graphics);
        // 在这里画能量条 / 进度条 / 文字，参考 LowCombustionScreen
    }
}
```

最后在 `client/MMClient` 的 `registerScreens` 里 `event.register(MMMenus.MY_MACHINE.get(), MyMachineScreen::new);`。

**⑥ 数据同步要点**：服务端和客户端之间用 `ContainerData`（只支持 int）。**`get()` 和 `set()` 都要实现**——`set()` 负责把服务端发来的值存到字段里，只写 `get()` 会导致界面永远显示 0（本项目就踩过这个坑）。

**⑦ 读配方**：直接查原版配方类型即可：

```java
Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager()
        .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(inputStack), level);

// 输出
ItemStack result = recipe.get().value().getResultItem(level.registryAccess());
```

---

### 16.4 加一个多方块结构

完整范例：**小型低端火力发电机**，核心文件：

- `generator/LowCombustionStructure.java` —— 结构校验
- `generator/LowCombustionControllerBlock.java` / `...BlockEntity.java` —— 控制器
- `generator/LowCombustionPortBlock*.java` / `...BlockEntity.java` —— 端口
- `compat/jei/MultiblockCategory.java` —— JEI 预览页

**① 先定规则**：画出 3×3×3 每层用什么方块，规定哪些方块可替换、每种最多几个。比如：

```
第 1 层：外壳 ×9
第 2 层：外壳 / 核心 / 控制器（控制器在某一面正中）
第 3 层：外壳 ×9
任一外壳可换成端口；能量口必须 1 个，物品/流体口各最多 1 个
```

**② 写校验器**：以控制器为基准，自动尝试四个水平方向（这样玩家怎么摆都能识别）：

```java
@Nullable
public static Formed validate(Level level, BlockPos controllerPos) {
    for (Direction direction : Direction.Plane.HORIZONTAL) {
        BlockPos core = controllerPos.relative(direction);
        // 遍历 core 周围 3×3×3，检查每个位置
        // 中心必须是核心；controllerPos 必须是控制器；其余是外壳或端口
        // 统计端口数量，返回 Formed 记录
    }
    return null;
}
```

校验结果用一个 record 存下来（核心、能量口、物品口、流体口坐标），控制器每 **20 tick** 重新校验一次即可，不要每 tick 扫 27 个方块：

```java
if (validateCooldown-- <= 0) {
    revalidate();
    validateCooldown = 20;
}
```

**③ 端口数量规则**：校验时用局部变量记 `energyPort / itemPort / fluidPort`，遇到第二个同类型直接返回 `null`；最后没有能量口也返回 `null`。

**④ 成型后**：控制器从 `Formed` 里拿端口坐标，用 `level.getBlockEntity(pos)` 取到端口 BE，读写它的缓存。方块被敲掉后下一次校验自然失败，发电逻辑要判空并清零状态。

**⑤ 性能**：结构校验只读 `level.getBlockState`，27 次很便宜；但**不要**每 tick 做，也不要每 tick 遍历大范围找控制器。

**⑥ JEI 预览（可选）**：照 `MultiblockCategory` 写一个 JEI 分类，按层画 3×3 物品图标，底部列出需求方块和数量区间，`getTooltip` 里返回“最少/最多几个”。

---

### 16.5 加一种流体

NeoForge 1.21 的流体要四样东西：**FluidType**（属性）、**Source/Flowing 两个 Fluid**、**LiquidBlock**（放在世界里的方块）、**Bucket**（桶）。

**① 注册类**（`registry/MMFluids.java`，下面用 `molten_slime` 举例，名字自己换）：

```java
public final class MMFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, MoreMachine.MOD_ID);
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, MoreMachine.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> MOLTEN_SLIME_TYPE = FLUID_TYPES.register("molten_slime",
            () -> new FluidType(FluidType.Properties.create()
                    .density(2000)
                    .viscosity(10000)
                    .temperature(1300)
                    .lightLevel(10)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> MOLTEN_SLIME =
            FLUIDS.register("molten_slime", () -> new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> MOLTEN_SLIME_FLOWING =
            FLUIDS.register("flowing_molten_slime", () -> new BaseFlowingFluid.Flowing(properties()));

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(MOLTEN_SLIME_TYPE, MOLTEN_SLIME, MOLTEN_SLIME_FLOWING)
                .block(MMBlocks.MOLTEN_SLIME_BLOCK)
                .bucket(MMItems.MOLTEN_SLIME_BUCKET)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(10);
    }
}
```

**② 方块 + 桶**：

```java
// MMBlocks
public static final DeferredBlock<LiquidBlock> MOLTEN_SLIME_BLOCK = BLOCKS.register("molten_slime",
        () -> new LiquidBlock((FlowingFluid) MMFluids.MOLTEN_SLIME.get(),
                BlockBehaviour.Properties.of()
                        .noCollission()
                        .strength(100.0F)
                        .noLootTable()));

// MMItems
public static final DeferredItem<BucketItem> MOLTEN_SLIME_BUCKET = ITEMS.register("molten_slime_bucket",
        () -> new BucketItem(MMFluids.MOLTEN_SLIME.get(),
                new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
```

**③ 注册顺序很重要**：在 `MoreMachine` 构造函数里**先注册流体类型和流体，再注册方块/物品**：

```java
MMFluids.FLUID_TYPES.register(modEventBus);
MMFluids.FLUIDS.register(modEventBus);
MMBlocks.BLOCKS.register(modEventBus);
MMItems.ITEMS.register(modEventBus);
```

**④ 客户端贴图与颜色**（客户端专用类）：

```java
@Mod(value = MoreMachine.MOD_ID, dist = Dist.CLIENT)
public final class MMClientFluids {
    public MMClientFluids(IEventBus modBus) {
        modBus.addListener(MMClientFluids::registerExtensions);
    }

    private static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(MoreMachine.MOD_ID, "block/molten_slime_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath(MoreMachine.MOD_ID, "block/molten_slime_flowing");
            }
            @Override public int getTintColor() {
                return 0xFF88FF88;
            }
        }, MMFluids.MOLTEN_SLIME_TYPE);
    }
}
```

**⑤ 资源**：

- `assets/ifmoremachine/textures/block/molten_slime_still.png`
- `assets/ifmoremachine/textures/block/molten_slime_flowing.png`
- `assets/ifmoremachine/blockstates/molten_slime.json`（`LiquidBlock` 用 `minecraft:block/water` 这类模型即可，参考原版水）
- `assets/ifmoremachine/models/item/molten_slime_bucket.json`
- lang：`fluid_type.ifmoremachine.molten_slime`、`block.ifmoremachine.molten_slime`、`item.ifmoremachine.molten_slime_bucket`

**⑥ 把流体当燃料**：在 `LowCombustionFuels.fluidItemsPerBucket` 里加一条即可，JEI 里的燃料页会自动多出这一条。

---

### 16.6 数据文件路径速查（1.21.1）

| 内容 | 路径 |
| --- | --- |
| 方块状态 | `assets/<id>/blockstates/<block>.json` |
| 方块模型 | `assets/<id>/models/block/<block>.json` |
| 物品模型 | `assets/<id>/models/item/<item>.json` |
| 方块贴图 | `assets/<id>/textures/block/<name>.png` |
| 物品贴图 | `assets/<id>/textures/item/<name>.png` |
| 语言 | `assets/<id>/lang/en_us.json`、`zh_cn.json` |
| 战利品表 | `data/<id>/loot_table/blocks/<block>.json`（**单数**） |
| 配方 | `data/<id>/recipe/<name>.json`（**单数**） |
| 方块标签 | `data/minecraft/tags/block/...` |
| 物品标签 | `data/minecraft/tags/item/...` |

有序配方：

```json
{
  "type": "minecraft:crafting_shaped",
  "category": "misc",
  "pattern": ["III", "IFI", "SSS"],
  "key": {
    "I": { "item": "minecraft:iron_ingot" },
    "F": { "tag": "industrialforegoing:machine_frame/pity" },
    "S": { "item": "minecraft:smooth_stone_slab" }
  },
  "result": { "count": 1, "id": "ifmoremachine:my_block" }
}
```

无序配方把 `pattern` / `key` 换成：

```json
"ingredients": [
  { "item": "minecraft:iron_ingot" },
  { "item": "minecraft:redstone" }
]
```

熔炉配方：

```json
{
  "type": "minecraft:smelting",
  "category": "misc",
  "ingredient": { "item": "minecraft:iron_ore" },
  "result": { "id": "minecraft:iron_ingot", "count": 1 },
  "experience": 0.7,
  "cookingtime": 200
}
```

---

### 16.7 踩过的坑（本项目真实遇到）

1. **`ContainerData.set()` 不实现** → 界面永远显示 0 / 未成形。`get` 和 `set` 都要写。
2. **`ItemStackHandler` 变化不会通知菜单** → 放在 `slotsChanged` 里的逻辑永远不执行；要么放到方块实体 tick，要么放到 `broadcastChanges`。
3. **`EnergyStorage` 的 `maxExtract = 0`** → 机器内部 `extractEnergy` 也会返回 0；内部扣电要自己写方法直接改 `energy` 字段。
4. **能量端口送不出去的电要放回缓存**，否则缓存永远填不满（本项目就是 250 FE 卡住的根因）。
5. **掉落物路径是 `loot_table` 单数**，写成 `loot_tables` 会导致方块被挖掉后什么都不掉。
6. **物品模型忘了写** → 物品栏里是紫黑方块。
7. **`createTickerHelper` 的方块实体类型必须和注册的一致**，否则 ticker 不执行。
8. **客户端类不要放在主包里直接被服务端加载**：用 `@Mod(value = MOD_ID, dist = Dist.CLIENT)` 或 `@EventBusSubscriber(value = Dist.CLIENT)`。
9. **方块状态多了/少了属性** → 模型加载失败，方块变紫黑；改了 `createBlockStateDefinition` 记得同步 blockstate JSON。
10. **流体注册顺序**：先 `FLUID_TYPES` → `FLUIDS` → 方块/桶，否则 `LiquidBlock` 构造时拿不到流体。
11. **多方块只认一个朝向** → 玩家摆反就不成形；校验时把四个水平方向都试一遍。
12. **JEI 催化剂挂错**：通用方块（比如端口）不要挂到具体机器的配方页上，否则所有用到该方块的地方都会冒出这台机器的配方。

---

### 16.8 调试与验证

| 手段 | 用法 |
| --- | --- |
| 自测命令 | `/ifmoremachine selftest`，服务端跑 14 项检查，结果写日志和聊天栏 |
| 快速搭结构 | `/ifmoremachine build`，在玩家面前搭一台并看向控制器 |
| 直接进存档 | `gradlew runClient -PquickPlayWorld=<存档文件夹名>` |
| 看日志 | `run/logs/latest.log`，搜 `SELFTEST` / `ERROR` / 你的模组 id |
| 重载资源 | 游戏里 `F3 + T`（模型/贴图），JEI 配方需要重启或 `/reload` |
| 断点调试 | IDEA 里 Debug 运行 `runClient`，在方块实体 tick 里打断点 |

> 加完新内容后，至少跑一次 `gradlew build` 和 `/ifmoremachine selftest`，确认没把原有机器弄坏。

---

## 17. 多设备开发（GitHub 同步）

仓库地址：**https://github.com/lingbin520/IndustrialForegoingMoreMachine**

### 新设备第一次拉取

1. 装好 **JDK 21**（`javac -version` 能看到 21）和 IntelliJ IDEA。
2. 克隆仓库：

   ```bash
   git clone https://github.com/lingbin520/IndustrialForegoingMoreMachine.git
   ```

3. IDEA：**File → Open** 选这个文件夹，等 Gradle 同步完成（首次会下载 NeoForge / Minecraft，约 1–2 GB）。
4. 如果新设备需要代理，在 `C:\Users\<用户名>\.gradle\gradle.properties`（用户级，不要写进项目）里加：

   ```properties
   systemProp.http.proxyHost=127.0.0.1
   systemProp.http.proxyPort=7890
   systemProp.https.proxyHost=127.0.0.1
   systemProp.https.proxyPort=7890
   ```

5. 命令行验证：Windows `gradlew.bat build`，Linux/macOS `./gradlew build`。

> `build/`、`run/`、`.gradle/`、`.idea/` 都在 `.gitignore` 里，不会被同步，换设备不用拷贝。

### 日常同步

```bash
git pull --rebase        # 开工前先拉
# ... 改代码 ...
gradlew.bat build        # 本地验证
git add -A
git commit -m "说明这次改了什么"
git push
```

> 如果 `git push` 报 `Recv failure: Connection was reset`，给 GitHub 单独配代理（只影响 github.com）：
>
> ```bash
> git config --global http.https://github.com.proxy http://127.0.0.1:7890
> ```

### CI

每次 push 到 `main`，GitHub Actions 会自动跑 `.github/workflows/build.yml`（`./gradlew build`），结果看仓库的 **Actions** 页或首页的 Build 徽章。

> CI 跑在 GitHub 的机器上、不走本机代理，所以项目里的 `gradle.properties` 不要写死代理（本项目已经把代理放在用户级配置里）。

### 小建议

- 发布前在本地跑一次 `gradlew clean build`，确认从零构建也能过；
- 换设备前先 `git push`，避免两边分叉；
- 注意 GitHub 单文件 100 MB 限制，大贴图建议压缩后再提交。