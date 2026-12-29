# 阳光动力

Minecraft 1.20.1 Fabric 太阳能发电模组。

Mod ID：`sunlight_power`

作者：`Furina-23`

## 安装

1. 使用 Minecraft 1.20.1、Java 17，安装 Fabric Loader 0.19.5 或更高版本及适用于 1.20.1 的 Fabric API 0.92.12 或更高版本。
2. 在 [GitHub Releases](https://github.com/Furina-23/sunlight_power/releases) 下载 `sunlight_power-fabric-1.20.1-0.2.0.jar`，放入游戏实例的 `mods` 文件夹。Team Reborn Energy 已内置，无需另装。

**从旧版更新前请备份存档：** 旧物品 ID 不再识别，已放置的太阳能板方块 ID 不变。

## 开源协议

本项目使用 GNU General Public License v3.0 或更高版本，详见 `LICENSE`。

## UI 贴图来源与许可

本项目太阳能板 UI 贴图源自 [SolarFluxReborn](https://github.com/dragon-forge/SolarFluxReborn) GitHub 仓库中的太阳能板 UI 贴图。已获得原作者对这些贴图进行使用和修改的明确许可；本项目在此注明来源。

## 发电规则

太阳能板分蓝、绿、红、橙、金五级。`generationPerTick`、`capacity` 和 `maxOutputPerSide` 是蓝色板的配置基数；每升一级，这三项都翻倍。物品充电速度不随等级变化。

| 等级 | 默认峰值发电（FE/tick） | 默认储能（FE） | 默认单面输出上限（FE/tick） |
| --- | ---: | ---: | ---: |
| I · 蓝 | 8 | 8000 | 16 |
| II · 绿 | 16 | 16000 | 32 |
| III · 红 | 32 | 32000 | 64 |
| IV · 橙 | 64 | 64000 | 128 |
| V · 金 | 128 | 128000 | 256 |

蓝色板保留原有配方。五级物品 ID 依次为 `sunlight_power:solar_panel_i`、`sunlight_power:solar_panel_ii`、`sunlight_power:solar_panel_iii`、`sunlight_power:solar_panel_iv`、`sunlight_power:solar_panel_v`。已放置的方块 ID 保持不变；旧物品 ID 不再识别。更新前请备份旧存档。太阳能板 II–V 各有两种工作台配方：用上一级太阳能板升级，或用阳光探测器直接合成。

主世界要求白天且上方为空气、可见天空，发电量随时刻变化。雨天乘以 `rainMultiplier`；雷暴优先使用 `thunderMultiplier`，不与雨天倍率叠乘。其他维度固定按该等级峰值的 25% 发电，不检查天空遮挡、昼夜或天气。结果向下取整为整数能量。

储能达到该等级容量后停止接收发电量。Fabric 能量接口每侧每 tick 的主动输出与外部抽取共享该等级的单面输出上限；顶部不输出能量。AE2 网络另有同值的每 tick 输出额度，物品充电受 `chargingSlotRate` 限制。

内部储能使用整数单位。AE2 的小数能量请求按实际请求供给，扣除储能时向上取整，单次可能损耗不足一个储能单位；模拟请求不会扣除能量。

## 从源码构建（仅供开发者）

构建是用 Gradle 把 Java 源码和模组资源编译、打包成可安装的 JAR。**只想玩模组，不需要构建**，直接下载上面提到的成品即可。

将 `JAVA_HOME` 指向 JDK 17 后，在仓库根目录运行：

```sh
./gradlew build
```

可安装的成品在 `build/libs/`；不要把带 `-sources` 的源码包放进 `mods` 文件夹。
