package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 单级返回栈快照。
 */
final class ReturnSnapshot {
    private final Plugin owner;
    private final MenuProvider provider;
    private final Map<String, Object> state;
    private final int page;
    private final int totalPages;

    ReturnSnapshot(Plugin owner, MenuProvider provider, Map<String, Object> state,
                   int page, int totalPages) {
        this.owner = owner;
        this.provider = provider;
        this.state = new LinkedHashMap<String, Object>(state);
        this.page = page;
        this.totalPages = totalPages;
    }

    Plugin getOwner() {
        return owner;
    }

    MenuProvider getProvider() {
        return provider;
    }

    Map<String, Object> getState() {
        return new LinkedHashMap<String, Object>(state);
    }

    int getPage() {
        return page;
    }

    int getTotalPages() {
        return totalPages;
    }
}
