package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.entity.Player;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 会话上下文实现。
 */
final class MenuContextImpl implements MenuContext {
    private final UUID sessionId;
    private final Player player;
    private final MenuProvider provider;
    private final Map<String, Object> state;
    private final MenuServiceImpl service;
    private int page;
    private int totalPages;

    MenuContextImpl(UUID sessionId, Player player, MenuProvider provider,
                    Map<String, Object> state, int page, int totalPages,
                    MenuServiceImpl service) {
        this.sessionId = sessionId;
        this.player = player;
        this.provider = provider;
        this.state = new LinkedHashMap<String, Object>();
        if (state != null) {
            for (Map.Entry<String, Object> entry : state.entrySet()) {
                if (entry.getKey() != null) {
                    this.state.put(entry.getKey(), entry.getValue());
                }
            }
        }
        this.page = Math.max(1, page);
        this.totalPages = Math.max(1, totalPages);
        this.service = service;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public MenuProvider getProvider() {
        return provider;
    }

    @Override
    public Map<String, Object> getState() {
        return state;
    }

    @Override
    public <T> T getArgument(String key, Class<T> type, T defaultValue) {
        if (key == null || type == null) {
            return defaultValue;
        }
        Object value = state.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (type.isInstance(value)) {
            return type.cast(value);
        }
        try {
            String text = String.valueOf(value);
            if (type == String.class) {
                return type.cast(text);
            }
            if (type == Integer.class) {
                return type.cast(Integer.valueOf(text));
            }
            if (type == Long.class) {
                return type.cast(Long.valueOf(text));
            }
            if (type == Double.class) {
                return type.cast(Double.valueOf(text));
            }
            if (type == Boolean.class) {
                return type.cast(Boolean.valueOf(text));
            }
        } catch (RuntimeException ignored) {
            return defaultValue;
        }
        return defaultValue;
    }

    @Override
    public String getString(String key, String defaultValue) {
        return getArgument(key, String.class, defaultValue);
    }

    @Override
    public int getPage() {
        return page;
    }

    @Override
    public int getTotalPages() {
        return totalPages;
    }

    @Override
    public void setPage(int page) {
        this.page = Math.max(1, page);
    }

    @Override
    public void setPage(int page, int totalPages) {
        this.page = Math.max(1, page);
        this.totalPages = Math.max(1, totalPages);
    }

    @Override
    public boolean hasParent() {
        return service.hasParent(player, sessionId);
    }

    @Override
    public String getParentMenuId() {
        return service.getParentMenuId(player, sessionId);
    }

    @Override
    public String format(String text) {
        if (text == null) {
            return null;
        }
        String result = text;
        Map<String, Object> placeholders = new LinkedHashMap<String, Object>(state);
        placeholders.put("player", player.getName());
        placeholders.put("menu_id", provider.getMenuId());
        placeholders.put("page", String.valueOf(page));
        placeholders.put("total_pages", String.valueOf(totalPages));
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}",
                    entry.getValue() == null ? "" : String.valueOf(entry.getValue()));
        }
        return service.applyPlaceholders(player, result);
    }

    @Override
    public List<String> format(List<String> lines) {
        List<String> result = new ArrayList<String>();
        if (lines != null) {
            for (String line : lines) {
                result.add(format(line));
            }
        }
        return result;
    }

    @Override
    public boolean refresh() {
        return service.refreshContext(player, sessionId);
    }

    @Override
    public boolean back() {
        return service.backFromContext(player, sessionId);
    }

    @Override
    public void close() {
        service.closeFromContext(player, sessionId);
    }

    @Override
    public boolean isCurrent() {
        return service.isCurrent(player, sessionId);
    }

    UUID getSessionId() {
        return sessionId;
    }
}
