package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单 ID 与所有者注册表。
 */
final class ProviderRegistry {
    private final Map<String, Registration> registrations = new LinkedHashMap<String, Registration>();

    synchronized boolean register(Plugin owner, MenuProvider provider) {
        String id = provider.getMenuId();
        if (registrations.containsKey(id)) {
            return false;
        }
        registrations.put(id, new Registration(owner, provider));
        return true;
    }

    synchronized Registration get(String menuId) {
        return registrations.get(menuId);
    }

    synchronized boolean unregister(Plugin owner, String menuId) {
        Registration registration = registrations.get(menuId);
        if (registration == null || registration.getOwner() != owner) {
            return false;
        }
        registrations.remove(menuId);
        return true;
    }

    synchronized List<Registration> removeOwner(Plugin owner) {
        List<Registration> removed = new ArrayList<Registration>();
        List<String> ids = new ArrayList<String>(registrations.keySet());
        for (String id : ids) {
            Registration registration = registrations.get(id);
            if (registration != null && registration.getOwner() == owner) {
                registrations.remove(id);
                removed.add(registration);
            }
        }
        return removed;
    }

    synchronized int size() {
        return registrations.size();
    }

    synchronized List<String> ids() {
        return new ArrayList<String>(registrations.keySet());
    }

    static final class Registration {
        private final Plugin owner;
        private final MenuProvider provider;
        private final String ownerName;

        private Registration(Plugin owner, MenuProvider provider) {
            this.owner = owner;
            this.provider = provider;
            this.ownerName = owner.getName();
        }

        Plugin getOwner() {
            return owner;
        }

        MenuProvider getProvider() {
            return provider;
        }

        String getOwnerName() {
            return ownerName;
        }
    }
}
