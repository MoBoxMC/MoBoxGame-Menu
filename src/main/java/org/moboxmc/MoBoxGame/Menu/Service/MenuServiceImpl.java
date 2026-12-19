package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Menu.API.MenuAction;
import org.moboxmc.MoBoxGame.Menu.API.MenuApi;
import org.moboxmc.MoBoxGame.Menu.API.MenuClick;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.API.MenuHolder;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;
import org.moboxmc.MoBoxGame.Menu.Config.MenuSettings;
import org.moboxmc.MoBoxGame.Menu.Integration.CommandSafety;
import org.moboxmc.MoBoxGame.Menu.Integration.ItemAdapter;
import org.moboxmc.MoBoxGame.Menu.Integration.PlaceholderAdapter;
import org.moboxmc.MoBoxGame.Menu.Integration.VersionAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MenuApi 的 Spigot 主线程实现。
 */
public final class MenuServiceImpl implements MenuApi {
    public static final String PERMISSION_USE = "moboxgame.menu.use";
    public static final String PERMISSION_ADMIN = "moboxgame.menu.admin";

    private final Plugin plugin;
    private final LibApi lib;
    private final ProviderRegistry providers;
    private final SessionIdentityRegistry identities;
    private final Map<UUID, MenuSession> sessions;
    private final Map<UUID, BoundedHistory<ReturnSnapshot>> histories;
    private final ItemAdapter itemAdapter;
    private volatile MenuSettings settings;
    private volatile MessageService messages;
    private volatile PlaceholderAdapter placeholders;
    private volatile boolean shutdown;

    public MenuServiceImpl(Plugin plugin, LibApi lib, MenuSettings settings,
                           MessageService messages, PlaceholderAdapter placeholders) {
        if (plugin == null || lib == null || settings == null || messages == null || placeholders == null) {
            throw new IllegalArgumentException("菜单服务依赖不能为空");
        }
        this.plugin = plugin;
        this.lib = lib;
        this.settings = settings;
        this.messages = messages;
        this.placeholders = placeholders;
        this.providers = new ProviderRegistry();
        this.identities = new SessionIdentityRegistry();
        this.sessions = new ConcurrentHashMap<UUID, MenuSession>();
        this.histories = new HashMap<UUID, BoundedHistory<ReturnSnapshot>>();
        this.itemAdapter = new ItemAdapter();
    }

    @Override
    public boolean register(Plugin owner, MenuProvider provider) {
        if (!canRegister(owner, provider)) {
            return false;
        }
        boolean registered = providers.register(owner, provider);
        if (registered) {
            debug("注册菜单：" + provider.getMenuId() + "，owner=" + owner.getName());
        } else {
            warn("菜单 ID 已被占用：" + provider.getMenuId());
        }
        return registered;
    }

    @Override
    public boolean unregister(Plugin owner, String menuId) {
        if (owner == null || menuId == null) {
            return false;
        }
        boolean removed = providers.unregister(owner, menuId);
        if (!removed) {
            return false;
        }
        closeOwnedSessions(owner, menuId);
        removeHistory(owner, menuId);
        debug("注销菜单：" + menuId + "，owner=" + owner.getName());
        return true;
    }

    @Override
    public void unregisterAll(Plugin owner) {
        if (owner == null) {
            return;
        }
        List<ProviderRegistry.Registration> removed = providers.removeOwner(owner);
        for (ProviderRegistry.Registration registration : removed) {
            closeOwnedSessions(owner, registration.getProvider().getMenuId());
            removeHistory(owner, registration.getProvider().getMenuId());
        }
    }

    @Override
    public boolean isRegistered(String menuId) {
        return menuId != null && providers.get(menuId) != null;
    }

    @Override
    public boolean open(Player player, String menuId, Map<String, Object> context) {
        if (player == null || menuId == null) {
            return false;
        }
        ProviderRegistry.Registration registration = providers.get(menuId);
        if (registration == null) {
            send(player, "general.unknown-menu", singleton("menu", menuId));
            return false;
        }
        return openInternal(player, registration.getOwner(), registration.getProvider(),
                context, extractPage(context), 1, true, true);
    }

    @Override
    public boolean open(Player player, MenuProvider provider, Map<String, Object> context) {
        if (provider == null) {
            return false;
        }
        ProviderRegistry.Registration registration = providers.get(provider.getMenuId());
        if (registration == null || registration.getProvider() != provider) {
            if (player != null) {
                send(player, "general.unknown-menu", singleton("menu", provider.getMenuId()));
            }
            return false;
        }
        return openInternal(player, registration.getOwner(), provider,
                context, extractPage(context), 1, true, true);
    }

    @Override
    public boolean open(Plugin owner, Player player, MenuProvider provider, Map<String, Object> context) {
        return openInternal(player, owner, provider, context, extractPage(context), 1, true, true);
    }

    @Override
    public boolean refresh(Player player) {
        if (player == null) {
            return false;
        }
        SessionIdentity identity = identities.get(player.getUniqueId());
        if (identity == null || !holderMatches(player, identity.getSessionId())) {
            identities.remove(player.getUniqueId());
            sessions.remove(player.getUniqueId());
            if (topHolderMatches(player)) {
                player.closeInventory();
            }
            return false;
        }
        return refreshBySession(player, identity);
    }

    @Override
    public boolean back(Player player) {
        if (player == null) {
            return false;
        }
        SessionIdentity identity = identities.get(player.getUniqueId());
        if (identity == null) {
            return false;
        }
        return backFromContext(player, identity.getSessionId());
    }

    @Override
    public boolean close(Player player) {
        if (player == null) {
            return false;
        }
        SessionIdentity identity = identities.get(player.getUniqueId());
        if (identity == null) {
            if (topHolderMatches(player)) {
                player.closeInventory();
                return true;
            }
            return false;
        }
        return closeFromContext(player, identity.getSessionId());
    }

    @Override
    public boolean isOpen(Player player, String menuId) {
        if (player == null || menuId == null) {
            return false;
        }
        SessionIdentity identity = identities.get(player.getUniqueId());
        return identity != null && menuId.equals(identity.getMenuId())
                && holderMatches(player, identity.getSessionId());
    }

    @Override
    public int getRegisteredMenuCount() {
        return providers.size();
    }

    @Override
    public List<String> getRegisteredMenuIds() {
        return providers.ids();
    }

    @Override
    public int getActiveSessionCount() {
        return sessions.size();
    }

    public void reload(MenuSettings newSettings, MessageService newMessages,
                       PlaceholderAdapter newPlaceholders) {
        if (newSettings == null || newMessages == null || newPlaceholders == null) {
            throw new IllegalArgumentException("重载依赖不能为空");
        }
        this.settings = newSettings;
        this.messages = newMessages;
        this.placeholders = newPlaceholders;
        List<MenuSession> snapshot = new ArrayList<MenuSession>(sessions.values());
        for (MenuSession session : snapshot) {
            Player player = session.getContext().getPlayer();
            if (player != null && player.isOnline()) {
                refreshBySession(player, session.getIdentity());
            }
        }
    }

    public void handleClick(InventoryClickEvent event) {
        if (event == null || event.getView() == null) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MenuHolder)) {
            return;
        }
        MenuHolder holder = (MenuHolder) top.getHolder();
        int rawSlot = event.getRawSlot();
        boolean topArea = rawSlot >= 0 && rawSlot < top.getSize();
        ClickType clickType = event.getClick();
        boolean dangerousBottom = clickType != null
                && (clickType.isShiftClick() || clickType == ClickType.NUMBER_KEY);
        if (InteractionPolicy.cancelClick(true, topArea, dangerousBottom,
                settings.isInterceptPlayerInventory())) {
            event.setCancelled(true);
        }
        if (!topArea || !(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        SessionIdentity identity = identities.get(player.getUniqueId());
        if (identity == null || !identity.getSessionId().equals(holder.getSessionId())) {
            return;
        }
        MenuSession session = sessions.get(player.getUniqueId());
        if (session == null || !session.getHolder().getSessionId().equals(holder.getSessionId())) {
            return;
        }
        if (!player.hasPermission(PERMISSION_USE) && !player.hasPermission(PERMISSION_ADMIN)) {
            send(player, "general.no-permission", Collections.<String, Object>emptyMap());
            return;
        }
        MenuAction action = session.getCanvas().getAction(rawSlot);
        if (action == null) {
            return;
        }
        MenuClick click = new MenuClick(rawSlot, rawSlot, clickType, event.getHotbarButton());
        try {
            session.getProvider().onClick(session.getContext(), click);
        } catch (Exception e) {
            error("处理菜单点击失败：menu=" + identity.getMenuId() + "，player=" + player.getName(), e);
            return;
        }
        executeAction(session.getContext(), action, click);
    }

    public void handleDrag(InventoryDragEvent event) {
        if (event == null || event.getView() == null) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MenuHolder)) {
            return;
        }
        boolean involvesTop = false;
        for (Integer rawSlot : event.getRawSlots()) {
            if (rawSlot != null && rawSlot.intValue() >= 0 && rawSlot.intValue() < top.getSize()) {
                involvesTop = true;
                break;
            }
        }
        if (InteractionPolicy.cancelDrag(true, involvesTop,
                settings.isInterceptPlayerInventory())) {
            event.setCancelled(true);
        }
    }

    public void handleClose(InventoryCloseEvent event) {
        if (event == null || event.getView() == null
                || !(event.getPlayer() instanceof Player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MenuHolder)) {
            return;
        }
        MenuHolder holder = (MenuHolder) top.getHolder();
        Player player = (Player) event.getPlayer();
        SessionIdentity identity = identities.get(player.getUniqueId());
        if (identity == null || !identity.getSessionId().equals(holder.getSessionId())) {
            return;
        }
        if (!identities.removeIfCurrent(player.getUniqueId(), holder.getSessionId())) {
            return;
        }
        MenuSession removed = sessions.remove(player.getUniqueId());
        clearHistory(player.getUniqueId());
        if (removed != null) {
            callOnClose(removed);
        }
    }

    public void handleQuit(Player player) {
        if (player == null) {
            return;
        }
        SessionIdentity identity = identities.remove(player.getUniqueId());
        MenuSession removed = sessions.remove(player.getUniqueId());
        clearHistory(player.getUniqueId());
        if (identity != null && removed != null) {
            callOnClose(removed);
        }
    }

    public void handleOwnerDisable(Plugin owner) {
        if (owner != null) {
            unregisterAll(owner);
        }
    }

    public void shutdown() {
        shutdown = true;
        List<MenuSession> snapshot = new ArrayList<MenuSession>(sessions.values());
        sessions.clear();
        identities.clear();
        synchronized (histories) {
            histories.clear();
        }
        for (MenuSession session : snapshot) {
            Player player = session.getContext().getPlayer();
            if (player != null && player.isOnline() && holderMatches(player, session.getIdentity().getSessionId())) {
                player.closeInventory();
            }
            callOnClose(session);
        }
    }

    public boolean hasParent(Player player, UUID sessionId) {
        if (!identities.isCurrent(player.getUniqueId(), sessionId)) {
            return false;
        }
        return peekValidSnapshot(player.getUniqueId()) != null;
    }

    public String getParentMenuId(Player player, UUID sessionId) {
        if (!identities.isCurrent(player.getUniqueId(), sessionId)) {
            return null;
        }
        ReturnSnapshot snapshot = peekValidSnapshot(player.getUniqueId());
        return snapshot == null ? null : snapshot.getProvider().getMenuId();
    }

    public boolean refreshContext(Player player, UUID sessionId) {
        if (!identities.isCurrent(player.getUniqueId(), sessionId)
                || !holderMatches(player, sessionId)) {
            return false;
        }
        SessionIdentity identity = identities.get(player.getUniqueId());
        return identity != null && refreshBySession(player, identity);
    }

    public boolean backFromContext(Player player, UUID sessionId) {
        if (!identities.isCurrent(player.getUniqueId(), sessionId)
                || !holderMatches(player, sessionId)) {
            return false;
        }
        ReturnSnapshot snapshot = popValidSnapshot(player.getUniqueId());
        if (snapshot == null) {
            return close(player);
        }
        boolean opened = openInternal(player, snapshot.getOwner(), snapshot.getProvider(),
                snapshot.getState(), snapshot.getPage(), snapshot.getTotalPages(), false, false);
        if (!opened) {
            close(player);
        }
        return opened;
    }

    public boolean closeFromContext(Player player, UUID sessionId) {
        if (!identities.isCurrent(player.getUniqueId(), sessionId)) {
            return false;
        }
        return close(player);
    }

    public boolean isCurrent(Player player, UUID sessionId) {
        return player != null && sessionId != null
                && identities.isCurrent(player.getUniqueId(), sessionId)
                && holderMatches(player, sessionId);
    }

    public String applyPlaceholders(Player player, String text) {
        return placeholders.apply(player, text);
    }

    private boolean openInternal(Player player, Plugin owner, MenuProvider provider,
                                 Map<String, Object> state, int page, int totalPages,
                                 boolean pushHistory, boolean sendErrors) {
        if (shutdown || player == null || owner == null || provider == null) {
            return false;
        }
        if (!Bukkit.isPrimaryThread()) {
            warn("拒绝在主线程外打开菜单：player=" + player.getName());
            return false;
        }
        if (!player.isOnline() || !owner.isEnabled()) {
            return false;
        }
        String menuId = provider.getMenuId();
        if (menuId == null || !menuId.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
            warn("菜单 ID 非法，拒绝打开：" + menuId);
            return false;
        }
        int size = provider.getSize();
        if (!MenuSettings.isValidSize(size)) {
            warn("菜单大小非法，拒绝打开：" + menuId + " = " + size);
            return false;
        }
        if (!canUse(player, provider)) {
            if (sendErrors) {
                send(player, "general.menu-permission", Collections.<String, Object>emptyMap());
            }
            return false;
        }

        UUID playerId = player.getUniqueId();
        UUID sessionId = UUID.randomUUID();
        MenuSession oldSession = sessions.get(playerId);
        MenuContextImpl context = new MenuContextImpl(sessionId, player, provider,
                state, page, totalPages, this);
        MenuCanvasImpl canvas = new MenuCanvasImpl(size);
        try {
            provider.render(context, canvas);
        } catch (Exception e) {
            error("绘制菜单失败：menu=" + menuId + "，player=" + player.getName(), e);
            if (sendErrors) {
                send(player, "general.internal-error", Collections.<String, Object>emptyMap());
            }
            return false;
        }

        String title = provider.getTitle(context);
        if (title == null) {
            title = menuId;
        }
        String formattedTitle = VersionAdapter.inventoryTitle(context.format(title));
        String ownerName = owner.getName();
        MenuHolder holder = new MenuHolder(sessionId, menuId, ownerName);
        Inventory inventory;
        try {
            inventory = Bukkit.createInventory(holder, size, formattedTitle);
            holder.setInventory(inventory);
            canvas.apply(inventory, context, itemAdapter);
        } catch (Exception e) {
            error("创建菜单 Inventory 失败：menu=" + menuId + "，player=" + player.getName(), e);
            if (sendErrors) {
                send(player, "general.internal-error", Collections.<String, Object>emptyMap());
            }
            return false;
        }

        SessionIdentity identity = new SessionIdentity(sessionId, menuId, ownerName);
        MenuSession newSession = new MenuSession(identity, owner, provider, context, canvas, holder, inventory);
        identities.install(playerId, identity);
        sessions.put(playerId, newSession);
        try {
            player.openInventory(inventory);
        } catch (Exception e) {
            if (oldSession == null) {
                identities.removeIfCurrent(playerId, sessionId);
                sessions.remove(playerId);
            } else {
                identities.install(playerId, oldSession.getIdentity());
                sessions.put(playerId, oldSession);
            }
            error("向玩家打开菜单失败：menu=" + menuId + "，player=" + player.getName(), e);
            if (sendErrors) {
                send(player, "general.internal-error", Collections.<String, Object>emptyMap());
            }
            return false;
        }

        if (pushHistory && oldSession != null
                && !oldSession.getProvider().getMenuId().equals(provider.getMenuId())) {
            pushHistory(playerId, oldSession);
        }
        if (oldSession != null) {
            callOnClose(oldSession);
        }
        debug("打开菜单：menu=" + menuId + "，player=" + player.getName()
                + "，session=" + sessionId);
        return true;
    }

    private boolean refreshBySession(Player player, SessionIdentity identity) {
        MenuSession session = sessions.get(player.getUniqueId());
        if (session == null || !session.getIdentity().getSessionId().equals(identity.getSessionId())) {
            return false;
        }
        MenuContext context = session.getContext();
        return openInternal(player, session.getOwner(), session.getProvider(),
                context.getState(), context.getPage(), context.getTotalPages(), false, false);
    }

    private void executeAction(MenuContext context, MenuAction action, MenuClick click) {
        if (action == null || context == null) {
            return;
        }
        try {
            switch (action.getType()) {
                case CLOSE:
                    context.close();
                    break;
                case BACK:
                    context.back();
                    break;
                case RUN_COMMAND:
                    runPlayerCommand(context.getPlayer(), action.getCommand());
                    break;
                case OPEN_MENU:
                    ProviderRegistry.Registration registration = providers.get(action.getMenuId());
                    if (registration == null) {
                        send(context.getPlayer(), "general.unknown-menu",
                                singleton("menu", action.getMenuId()));
                    } else {
                        openInternal(context.getPlayer(), registration.getOwner(), registration.getProvider(),
                                action.getContext(), extractPage(action.getContext()), 1,
                                action.isPushHistory(), true);
                    }
                    break;
                case CUSTOM:
                    action.getHandler().handle(context, click);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            error("执行菜单动作失败：menu=" + context.getProvider().getMenuId()
                    + "，player=" + context.getPlayer().getName(), e);
        }
    }

    private void runPlayerCommand(Player player, String command) {
        CommandSafety safety = settings.getCommandSafety();
        String normalized = safety.normalize(command);
        if (normalized == null || !safety.isAllowed(normalized)) {
            warn("拒绝未授权菜单命令：player=" + player.getName() + "，command=" + command);
            return;
        }
        if (!player.performCommand(normalized)) {
            warn("菜单命令执行失败：player=" + player.getName() + "，command=" + normalized);
        }
    }

    private boolean canRegister(Plugin owner, MenuProvider provider) {
        if (shutdown || owner == null || provider == null || !owner.isEnabled()) {
            return false;
        }
        String id = provider.getMenuId();
        if (id == null || !id.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
            warn("拒绝注册非法菜单 ID：" + id);
            return false;
        }
        int size = provider.getSize();
        if (!MenuSettings.isValidSize(size)) {
            warn("拒绝注册非法菜单大小：" + id + " = " + size);
            return false;
        }
        return true;
    }

    private boolean canUse(Player player, MenuProvider provider) {
        if (!player.hasPermission(PERMISSION_USE) && !player.hasPermission(PERMISSION_ADMIN)) {
            return false;
        }
        String permission = provider.getPermission();
        return permission == null || permission.trim().isEmpty() || player.hasPermission(permission);
    }

    private void closeOwnedSessions(Plugin owner, String menuId) {
        List<MenuSession> snapshot = new ArrayList<MenuSession>(sessions.values());
        for (MenuSession session : snapshot) {
            if (session.getOwner() == owner && session.getProvider().getMenuId().equals(menuId)) {
                Player player = session.getContext().getPlayer();
                if (player != null) {
                    closeFromContext(player, session.getIdentity().getSessionId());
                }
            }
        }
    }

    private void callOnClose(MenuSession session) {
        try {
            session.getProvider().onClose(session.getContext());
        } catch (Exception e) {
            error("菜单关闭回调失败：menu=" + session.getProvider().getMenuId()
                    + "，player=" + session.getContext().getPlayer().getName(), e);
        }
    }

    private boolean topHolderMatches(Player player) {
        return player != null
                && player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder;
    }

    private boolean holderMatches(Player player, UUID sessionId) {
        if (player == null || sessionId == null) {
            return false;
        }
        Inventory top = player.getOpenInventory().getTopInventory();
        return top.getHolder() instanceof MenuHolder
                && ((MenuHolder) top.getHolder()).getSessionId().equals(sessionId);
    }

    private void pushHistory(UUID playerId, MenuSession session) {
        synchronized (histories) {
            BoundedHistory<ReturnSnapshot> stack = histories.get(playerId);
            if (stack == null) {
                stack = new BoundedHistory<ReturnSnapshot>(settings.getMaxHistory());
                histories.put(playerId, stack);
            }
            stack.push(new ReturnSnapshot(session.getOwner(), session.getProvider(),
                    session.getContext().getState(), session.getContext().getPage(),
                    session.getContext().getTotalPages()));
        }
    }

    private ReturnSnapshot peekValidSnapshot(UUID playerId) {
        synchronized (histories) {
            BoundedHistory<ReturnSnapshot> stack = histories.get(playerId);
            if (stack == null) {
                return null;
            }
            while (!stack.isEmpty()) {
                ReturnSnapshot snapshot = stack.peek();
                if (isProviderUsable(snapshot)) {
                    return snapshot;
                }
                stack.pop();
            }
            histories.remove(playerId);
            return null;
        }
    }

    private ReturnSnapshot popValidSnapshot(UUID playerId) {
        synchronized (histories) {
            BoundedHistory<ReturnSnapshot> stack = histories.get(playerId);
            if (stack == null) {
                return null;
            }
            while (!stack.isEmpty()) {
                ReturnSnapshot snapshot = stack.pop();
                if (isProviderUsable(snapshot)) {
                    if (stack.isEmpty()) {
                        histories.remove(playerId);
                    }
                    return snapshot;
                }
            }
            histories.remove(playerId);
            return null;
        }
    }

    private boolean isProviderUsable(ReturnSnapshot snapshot) {
        if (snapshot == null || snapshot.getOwner() == null || !snapshot.getOwner().isEnabled()) {
            return false;
        }
        ProviderRegistry.Registration registration = providers.get(snapshot.getProvider().getMenuId());
        return registration == null || registration.getProvider() == snapshot.getProvider();
    }

    private void removeHistory(Plugin owner, String menuId) {
        synchronized (histories) {
            List<UUID> empty = new ArrayList<UUID>();
            for (Map.Entry<UUID, BoundedHistory<ReturnSnapshot>> entry : histories.entrySet()) {
                BoundedHistory<ReturnSnapshot> stack = entry.getValue();
                List<ReturnSnapshot> retained = new ArrayList<ReturnSnapshot>();
                for (ReturnSnapshot snapshot : stack.snapshot()) {
                    if (snapshot.getOwner() != owner
                            || !snapshot.getProvider().getMenuId().equals(menuId)) {
                        retained.add(snapshot);
                    }
                }
                if (retained.isEmpty()) {
                    empty.add(entry.getKey());
                } else {
                    stack.retain(retained);
                }
            }
            for (UUID playerId : empty) {
                histories.remove(playerId);
            }
        }
    }

    private void clearHistory(UUID playerId) {
        synchronized (histories) {
            histories.remove(playerId);
        }
    }

    private int extractPage(Map<String, Object> context) {
        if (context == null) {
            return 1;
        }
        Object value = context.get("page");
        if (value instanceof Number) {
            return Math.max(1, ((Number) value).intValue());
        }
        if (value != null) {
            try {
                return Math.max(1, Integer.parseInt(String.valueOf(value)));
            } catch (NumberFormatException ignored) {
                return 1;
            }
        }
        return 1;
    }

    private void send(Player player, String key, Map<String, ?> placeholders) {
        MessageService current = messages;
        if (player != null && current != null) {
            player.sendMessage(current.prefix() + current.get(key, placeholders));
        }
    }

    private Map<String, ?> singleton(String key, Object value) {
        Map<String, Object> placeholders = new HashMap<String, Object>();
        placeholders.put(key, value);
        return placeholders;
    }

    private void debug(String message) {
        if (settings.isDebug()) {
            lib.getPlatform().getLogger().info("[DEBUG] " + message);
        }
    }

    private void warn(String message) {
        lib.getPlatform().getLogger().warn(message);
    }

    private void error(String message, Throwable throwable) {
        lib.getPlatform().getLogger().error(message, throwable);
    }
}
