# CreateJS

面向 **Minecraft 1.21.1 NeoForge + Create 6.0 + KubeJS 7** 的现代全功能整合包开发附属模组，兼容原版 `KubeJS Create` 脚本语法并完整开放 Create 6.0 扩展能力。

## 主要功能

- **全套 Create 6.0 配方 Schema 与修复**：完整支持 17 种 Create 配方，修复物品标签被误判为流体输入的解析问题，支持概率输出简写（如 `'2x minecraft:iron_nugget @ 50%'`）与 `replaceOutput` 概率/组件保留。
- **Create 6.0 官方扩展点**：自定义鼓风机加工类型（支持热重载加工规则表）、可热重载方块应力系统、烈焰人燃烧室燃料 DataMap、土豆加农炮弹药数据包注册表、动力臂交互点、动态结构规则与挂载行为、流体管道碰撞反应、显示链接、蓝图大炮与列车传送门轨道。
- **高级物流、列车与机器离散事件**：提供 `CreateLogistics` 与 `CreateRailways` 全局脚本绑定，以及打包机、青蛙港、列车、工作盆、机械手、注液器与动态结构装拆的离散运行时事件（零监听短路，零每 tick 轮询）。
- **自定义 Builder、客户端提示与 ProbeJS**：内置 `create:sequenced_assembly`、`create:sandpaper`（支持自定义耐久）、`create:package` 物品构建器，客户端热重载 Create 调色板 Tooltip、工程师护目镜悬停面板以及完整 `createjs.d.ts` 类型声明。

## 注意事项

- 本模组完整替代旧版 `kubejs_create`（KubeJS Create），请勿同时安装两者。
