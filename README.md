# MoBoxGame-Menu

MoBoxGame 系列 Spigot 后端共享箱子菜单基础插件。插件只提供通用菜单 API、会话、安全检查、静态 YAML 菜单和分页能力，不保存任何业务菜单数据。

## 运行要求

- Spigot 或 Paper，已验证 1.8.8 与 Paper 26.3。
- 必须安装 `MoBoxGame-Lib`，本插件通过 Bukkit ServicesManager 获取共享 `LibApi`。
- Java 8 字节码，可由 Java 8 及更高版本服务端加载。
- `PlaceholderAPI` 可选；未安装时 `%placeholder%` 原样保留。

## 安装

1. 将 `MoBoxGame-Lib-Spigot.jar` 放入服务端 `plugins/`。
2. 将 `MoBoxGame-Menu.jar` 放入服务端 `plugins/`。
3. 启动一次服务端，插件会释放：

```text
plugins/MoBoxGame-Menu/
  config.yml
  messages.yml
  menus/
    example.yml
```

已有文件不会在启动或重载时被覆盖。

## 配置

`config.yml` 只保存通用菜单行为：

| 键 | 默认值 | 说明 |
|---|---|---|
| `default-size` | `27` | Provider 未指定有效大小时的默认值 |
| `intercept-player-inventory` | `true` | 是否拦截菜单打开时玩家背包区域的交互 |
| `debug` | `false` | 输出更多菜单调试日志 |
| `session.max-history` | `16` | 每名玩家的返回栈上限 |
| `actions.command-allowlist` | `menu`、`spawn`、`lobby` | 允许由菜单执行的命令首段白名单 |
| `integration.placeholderapi-enabled` | `true` | 是否启用可选 PlaceholderAPI 解析 |
| `filler.*` | 灰色玻璃板 | 全局默认填充物 |

菜单支持 `9`、`18`、`27`、`36`、`45`、`54` 格。顶层菜单点击、拖拽、Shift 点击和数字键始终取消；`intercept-player-inventory: true` 时玩家背包区域交互也全部取消。

## 命令与权限

| 命令 | 权限 | 说明 |
|---|---|---|
| `/menu status` | `moboxgame.menu.admin` | 查看 Lib、已注册菜单和活动会话数量 |
| `/menu reload` | `moboxgame.menu.admin` | 重载配置、消息和本插件静态菜单 |
| `/menu open <player> <menuId>` | `moboxgame.menu.admin` | 为在线玩家打开菜单 |

玩家通过业务插件打开菜单时需要 `moboxgame.menu.use`，默认授予所有玩家。管理权限默认仅授予 OP。

## 静态菜单

在 `plugins/MoBoxGame-Menu/menus/` 放入 `.yml` 文件。最简示例：

```yaml
id: example
size: 27
title: "&8菜单 &7({page}/{total_pages})"
permission: moboxgame.menu.use

items:
  close:
    slot: 22
    material: BARRIER
    name: "&c关闭"
    lore:
      - "&7点击关闭菜单"
    action:
      type: close
```

### 动作

```yaml
# 关闭当前菜单
action:
  type: close

# 返回上一级；没有历史时关闭
action:
  type: back

# 仅执行 actions.command-allowlist 内的玩家命令
action:
  type: run-command
  command: menu help

# 打开另一个已注册菜单
action:
  type: open-menu
  menu-id: other-menu
  push-history: true
```

未知、带换行或不在白名单中的命令会被拒绝。

### 布局与分页

```yaml
layout:
  - "#########"
  - "#       #"
  - "#########"

symbols:
  "#":
    material: STAINED_GLASS_PANE
    data: 15
    name: " "

pagination:
  content-slots: [10, 11, 12, 13, 14, 15, 16]
  page-size: 7
  previous-slot: 18
  next-slot: 26
  previous:
    material: ARROW
    name: "&e上一页"
  next:
    material: ARROW
    name: "&e下一页"
  items:
    - material: PAPER
      name: "&b条目 {index}"
      lore:
        - "&7第 {page}/{total_pages} 页"
      repeat: 12
```

可用占位符包括 `{player}`、`{menu_id}`、`{page}`、`{total_pages}`、`{index}` 以及菜单上下文中的自定义值。PlaceholderAPI 占位符在可选依赖存在时解析。

## 材质兼容

菜单材质名优先使用 Bukkit 名称；旧 data 值会安全转换为新版对应材质。常用旧名称如 `STAINED_GLASS_PANE`、`WOOL`、`CARPET`、`STAINED_CLAY`、`SKULL_ITEM` 和 `THIN_GLASS` 均可在新旧服务端间使用。现代名称也会尽量映射回 1.8.8。

## 常见问题

- 菜单打不开：确认业务插件已注册该 `menuId`，玩家具有 `moboxgame.menu.use`，并且菜单大小为允许值。
- 菜单文字包含 `%placeholder%` 但未解析：确认 PlaceholderAPI 已安装并启用。
- 命令按钮无反应：确认命令首段存在于 `actions.command-allowlist`。
- 重载后业务动态菜单消失：业务插件需要重新注册；`/menu reload` 只负责本插件配置、消息和静态菜单。
