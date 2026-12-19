package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.plugin.Plugin;
import org.junit.Test;
import org.moboxmc.MoBoxGame.Menu.API.MenuCanvas;
import org.moboxmc.MoBoxGame.Menu.API.MenuClick;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ProviderRegistryTest {
    @Test
    public void registrationIsUniqueAndOwnerScoped() {
        ProviderRegistry registry = new ProviderRegistry();
        Plugin firstOwner = plugin("owner-a");
        Plugin secondOwner = plugin("owner-b");
        assertTrue(registry.register(firstOwner, provider("alpha")));
        assertFalse(registry.register(secondOwner, provider("alpha")));
        assertFalse(registry.unregister(secondOwner, "alpha"));
        assertTrue(registry.unregister(firstOwner, "alpha"));
        assertNull(registry.get("alpha"));
        assertNull(registry.get("unknown"));
    }

    @Test
    public void ownerRemovalCleansRegistrationForPluginShutdown() {
        ProviderRegistry registry = new ProviderRegistry();
        Plugin owner = plugin("owner-a");
        registry.register(owner, provider("alpha"));
        registry.register(owner, provider("beta"));
        registry.register(plugin("owner-b"), provider("gamma"));

        assertEquals(2, registry.removeOwner(owner).size());
        assertEquals(1, registry.size());
        assertNull(registry.get("alpha"));
        assertEquals("gamma", registry.ids().get(0));
    }

    private MenuProvider provider(final String id) {
        return new MenuProvider() {
            @Override
            public String getMenuId() {
                return id;
            }

            @Override
            public int getSize() {
                return 27;
            }

            @Override
            public String getTitle(MenuContext context) {
                return id;
            }

            @Override
            public void render(MenuContext context, MenuCanvas canvas) {
            }

            @Override
            public void onClick(MenuContext context, MenuClick click) {
            }
        };
    }

    private Plugin plugin(final String name) {
        return (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(),
                new Class<?>[]{Plugin.class}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if ("getName".equals(method.getName())) {
                            return name;
                        }
                        if ("isEnabled".equals(method.getName())) {
                            return Boolean.TRUE;
                        }
                        if ("toString".equals(method.getName())) {
                            return name;
                        }
                        Class<?> type = method.getReturnType();
                        if (type == boolean.class) {
                            return Boolean.FALSE;
                        }
                        if (type == int.class) {
                            return Integer.valueOf(0);
                        }
                        return null;
                    }
                });
    }
}
