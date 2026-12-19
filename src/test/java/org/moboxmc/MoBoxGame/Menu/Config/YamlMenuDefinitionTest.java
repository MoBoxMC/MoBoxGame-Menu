package org.moboxmc.MoBoxGame.Menu.Config;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Config.MapConfig;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class YamlMenuDefinitionTest {
    @Test
    public void loadsStaticMenuAndSafeAction() throws Exception {
        MenuSettings settings = settings();
        File file = File.createTempFile("moboxgame-menu-", ".yml");
        try {
            write(file, "id: sample\n"
                    + "size: 27\n"
                    + "title: '&8Sample {page}/{total_pages}'\n"
                    + "items:\n"
                    + "  close:\n"
                    + "    slot: 22\n"
                    + "    material: BARRIER\n"
                    + "    name: '&cClose'\n"
                    + "    action:\n"
                    + "      type: close\n"
                    + "pagination:\n"
                    + "  content-slots: [10, 11]\n"
                    + "  page-size: 2\n"
                    + "  previous-slot: 18\n"
                    + "  next-slot: 26\n"
                    + "  items:\n"
                    + "    - material: PAPER\n"
                    + "      name: '&f{index}'\n"
                    + "      repeat: 3\n");
            YamlMenuDefinition definition = YamlMenuDefinition.load(
                    file, settings, settings.getCommandSafety());
            assertEquals("sample", definition.getMenuId());
            assertEquals(27, definition.getSize());
            assertEquals("&8Sample {page}/{total_pages}", definition.getTitle(null));
            assertEquals(null, definition.getPermission());
        } finally {
            if (file.isFile() && !file.delete()) {
                file.deleteOnExit();
            }
        }
    }

    @Test(expected = MenuConfigException.class)
    public void rejectsCommandOutsideAllowlist() throws Exception {
        MenuSettings settings = settings();
        File file = File.createTempFile("moboxgame-menu-", ".yml");
        try {
            write(file, "id: unsafe\n"
                    + "size: 9\n"
                    + "items:\n"
                    + "  bad:\n"
                    + "    slot: 0\n"
                    + "    material: PAPER\n"
                    + "    action:\n"
                    + "      type: run-command\n"
                    + "      command: op PLAYER\n");
            YamlMenuDefinition.load(file, settings, settings.getCommandSafety());
        } finally {
            if (file.isFile() && !file.delete()) {
                file.deleteOnExit();
            }
        }
    }

    private MenuSettings settings() throws MenuConfigException {
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("config-version", Integer.valueOf(1));
        root.put("default-size", Integer.valueOf(27));
        root.put("debug", Boolean.FALSE);
        Map<String, Object> actions = new LinkedHashMap<String, Object>();
        actions.put("command-allowlist", java.util.Arrays.asList("menu"));
        root.put("actions", actions);
        Map<String, Object> filler = new LinkedHashMap<String, Object>();
        filler.put("enabled", Boolean.FALSE);
        root.put("filler", filler);
        return MenuSettings.load(new MapConfig(root));
    }

    private void write(File file, String content) throws Exception {
        Writer writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
        try {
            writer.write(content);
        } finally {
            writer.close();
        }
    }
}
