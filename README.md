<div align="center">

# PlainCraft Adorable Hamster Food Stack Fix

**Adorable Hamster Pets 可配置食物堆叠修复补丁（Minecraft 1.21.1 · Fabric）**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Environment Both](https://img.shields.io/badge/Environment-Client%20%26%20Server-5B9BD5?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![License 未声明](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Adorable-Hamster-Food-Stack-Fix?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Adorable-Hamster-Food-Stack-Fix/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Adorable-Hamster-Food-Stack-Fix?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Adorable-Hamster-Food-Stack-Fix/issues)

</div>

## 解决的问题

在 **Adorable Hamster Pets `3.6.0-1.21.1+fabric`** 中，6 种可配置食物的 `ConfigurableFoodItem` 会为每个独立 `ItemStack` 动态创建新的复合数据组件原型，并在客户端按堆修改组件属性。Minecraft 在判断两个物品堆叠能否合并时会比对组件原型，导致这 6 种食物始终无法堆叠。

受影响物品：

- 黄瓜（`cucumber`）
- 黄瓜片（`sliced cucumber`）
- 四季豆（`green beans`）
- 蒸四季豆（`steamed green beans`）
- 仓鼠混合粮（`hamster food mix`）
- 奶酪（`cheese`）

本补丁不修改上游模组 JAR，也不改动已有存档数据。

## 目标模组与运行端

| 项 | 值 |
| --- | --- |
| 模组 ID | `plaincraft_adorable_hamster_food_stack_fix` |
| 当前版本 | `0.1.0-local` |
| 目标上游模组 | `adorablehamsterpets`（`=3.6.0-1.21.1+fabric`） |
| 运行端（`environment`） | `*`（客户端与服务端双端通用） |
| 许可证 | 未在 `fabric.mod.json` 中声明 |

## 实现机制

通过 Mixin（`ConfigurableFoodItemMixin`，目标类 `net.dawson.adorablehamsterpets.item.custom.ConfigurableFoodItem`）与动态组件映射实现：

1. **单例稳定组件原型**：拦截 `Item.components()`（intermediary `method_57347`），为每个受影响物品实例懒加载并缓存一个稳定的 `DynamicFoodComponentMap`，保证同种食物的所有 `ItemStack` 共享同一组件映射引用。
2. **动态配置实时生效**：`DynamicFoodComponentMap` 在读取 `DataComponents.FOOD` 时实时读取上游的 `nutritionSupplier` 与 `saturationSupplier`，并在数值变化时原子刷新缓存的 `FoodProperties` 快照。
3. **禁用客户端按堆改写**：在 `Item.inventoryTick`（intermediary `method_7888`）头部取消上游仅在客户端按堆覆写组件的逻辑，防止组件状态分叉。

```mermaid
flowchart LR
    A["ItemStack.components()"] --> B["ConfigurableFoodItemMixin (method_57347)"]
    B --> C["单例 DynamicFoodComponentMap"]
    C --> D["读取 nutritionSupplier / saturationSupplier"]
    D --> E["按数值快照缓存 FoodProperties"]
    F["inventoryTick (method_7888)"] --> G["头部取消客户端按堆修改"]
```

## 依赖关系

- `fabricloader`: `>=0.16.14`
- `minecraft`: `1.21.1`
- `java`: `>=21`
- `adorablehamsterpets`: `=3.6.0-1.21.1+fabric`

## 构建方式

环境要求：JDK 21+，使用仓库自带 Gradle Wrapper。

```powershell
.\gradlew.bat build
```

构建产物输出至 `build/libs/`。

## 整合包当前状态

- 已集成并启用，用于修复整合包内 Adorable Hamster Pets `3.6.0` 上述 6 种食物无法堆叠的问题。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
