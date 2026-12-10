# CreateJS

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Documentation:** [English Wiki (Default)](https://github.com/hp3081925122/CreateJS/wiki) | [简体中文文档 (Wiki)](https://github.com/hp3081925122/CreateJS/wiki/Home-zh)

A modern, full-featured **KubeJS 7** addon for **Minecraft 1.21.1 NeoForge** and **Create 6.0**, built as a clean drop-in replacement for the discontinued legacy `KubeJS Create` addon while exposing Create 6.0's new official registries, data maps, logistics, railways, and client tooltip APIs.

## Highlights

- **Complete Create 6.0 Recipe Schemas & Fixes**: Supports all 17 Create recipe types, fixes the legacy `#tag` item-vs-fluid parsing bug (`#c:plates/iron` is no longer misclassified as a fluid ingredient), supports probability output shorthand (`'2x minecraft:iron_nugget @ 50%'`), and preserves chance & components during `replaceOutput`.
- **Create 6.0 Official Extension Points**: Custom fan processing types + reloadable fan rules, reloadable block stress overrides, Blaze Burner fuel NeoForge DataMaps, Potato Cannon ammo datapack registry, Mechanical Arm interaction points, Contraption movement checks & behaviours, pipe fluid flow/spill reactions, Display Link sources/targets, Schematiccannon hooks, and Train Portal Tracks.
- **Advanced Logistics, Railways & Discrete Runtime Events**: Global `CreateLogistics` and `CreateRailways` script bindings, custom unpacking handlers / inventory identifiers / item filter attributes, plus zero-overhead discrete runtime events for Packagers, Frogports, Trains, Track Graphs, Basins, Deployers, Spouts, and Contraption assembly/disassembly.
- **Custom Item Builders, Client UI & ProbeJS**: Includes `create:sequenced_assembly`, `create:sandpaper` (with custom max durability support), and `create:package` builders, hot-reloadable Create palette item tooltips and Engineer's Goggles hover panels, automatic `AllDataComponents` registration, and bundled `createjs.d.ts` definitions.

## Requirements

- **Minecraft**: `1.21.1`
- **NeoForge**: `21.1+`
- **Create**: `6.0+`
- **KubeJS**: `2101.7+`

> **Important:** CreateJS completely replaces the legacy `kubejs_create` (`KubeJS Create`) mod and keeps compatible script syntax. Do not install both mods at the same time — CreateJS will detect `kubejs_create` and stop startup with a clear message.

## Wiki Navigation

| English (Default) | 简体中文 |
| --- | --- |
| [Home](https://github.com/hp3081925122/CreateJS/wiki) | [首页 (中文)](https://github.com/hp3081925122/CreateJS/wiki/Home-zh) |
| [Recipes & Outputs](https://github.com/hp3081925122/CreateJS/wiki/Recipes-and-Outputs) | [配方与概率输出](https://github.com/hp3081925122/CreateJS/wiki/Recipes-and-Outputs-zh) |
| [Item Builders](https://github.com/hp3081925122/CreateJS/wiki/Item-Builders) | [自定义物品构建器](https://github.com/hp3081925122/CreateJS/wiki/Item-Builders-zh) |
| [Classic Events](https://github.com/hp3081925122/CreateJS/wiki/Classic-Events) | [原版兼容启动期事件](https://github.com/hp3081925122/CreateJS/wiki/Classic-Events-zh) |
| [Create 6.0 Extensions](https://github.com/hp3081925122/CreateJS/wiki/Create-6-Extensions) | [Create 6.0 官方扩展点](https://github.com/hp3081925122/CreateJS/wiki/Create-6-Extensions-zh) |
| [Logistics, Railways & Machines](https://github.com/hp3081925122/CreateJS/wiki/Logistics-Railways-and-Machines) | [物流、列车与机器离散事件](https://github.com/hp3081925122/CreateJS/wiki/Logistics-Railways-and-Machines-zh) |
| [Client Tooltips & Goggles](https://github.com/hp3081925122/CreateJS/wiki/Client-Tooltips-and-Goggles) | [客户端 Tooltip、护目镜与 ProbeJS](https://github.com/hp3081925122/CreateJS/wiki/Client-Tooltips-and-Goggles-zh) |
| [Reference & FAQ](https://github.com/hp3081925122/CreateJS/wiki/Reference-and-FAQ) | [事件总表与常见问题](https://github.com/hp3081925122/CreateJS/wiki/Reference-and-FAQ-zh) |

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
