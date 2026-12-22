package bleach.a32k.module;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

final class LegacyConfig {
    private final Path directory;

    LegacyConfig(Path directory) {
        this.directory = directory;
    }

    Properties read(List<Module> modules) throws IOException {
        Properties values = new Properties();
        for (String line : lines("modules.txt")) copyPair(values, line, ".enabled");
        for (String line : lines("binds.txt")) copyPair(values, line, ".key");
        copyTabs(values, lines("clickgui.txt"));
        List<String> settings = lines("settings.txt");
        List<String> windows = lines("clickguitext.txt");
        for (Module module : modules) {
            copySettings(values, module, settings);
            copyWindows(values, module, windows);
        }
        return values;
    }

    private static void copySettings(Properties values, Module module, List<String> lines) {
        for (String line : lines) {
            String[] parts = line.split(":", -1);
            if (!parts[0].equals(module.name)) continue;
            List<Setting> settings = module.settings();
            for (int i = 0; i < settings.size(); i++) {
                Setting setting = settings.get(i);
                int index = legacySettingIndex(module.name, i) + 1;
                if (index >= parts.length) continue;
                if (setting instanceof Setting.Mode) {
                    ((Setting.Mode) setting).loadLegacyIndex(parts[index]);
                    values.setProperty(module.name + ".setting." + setting.name, setting.save());
                } else {
                    values.setProperty(module.name + ".setting." + setting.name, parts[index]);
                }
            }
        }
    }

    private static int legacySettingIndex(String module, int index) {
        if ("TreeAura".equals(module) && index >= 2) return index + 1;
        if ("StashFinder".equals(module) && index >= 3) {
            return new int[] {4, 6, 7, 9, 10}[index - 3];
        }
        return index;
    }

    private static void copyWindows(Properties values, Module module, List<String> lines) {
        for (String line : lines) {
            String[] parts = line.split(":");
            if (parts.length != 4 || !parts[0].equals(module.name)) continue;
            int index;
            try {
                index = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ignored) {
                continue;
            }
            if (index >= 0 && index < module.windows().size()) {
                String prefix = module.name + "." + module.windows().get(index).title;
                values.setProperty(prefix + ".x", parts[2]);
                values.setProperty(prefix + ".y", parts[3]);
            }
        }
    }

    private static void copyTabs(Properties values, List<String> lines) {
        Category[] categories = Category.values();
        int index = 0;
        for (String line : lines) {
            if (index >= categories.length) break;
            String[] parts = line.split(":");
            if (parts.length != 2) continue;
            String name = categories[index++].name();
            values.setProperty(name + ".x", parts[0]);
            values.setProperty(name + ".y", parts[1]);
        }
    }

    private static void copyPair(Properties values, String line, String suffix) {
        String[] parts = line.split(":", 2);
        if (parts.length == 2) values.setProperty(parts[0] + suffix, parts[1]);
    }

    private List<String> lines(String name) throws IOException {
        Path file = directory.resolve(name);
        return Files.isRegularFile(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : Collections.emptyList();
    }
}
