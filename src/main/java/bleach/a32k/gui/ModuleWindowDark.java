package bleach.a32k.gui;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ModuleWindowDark {
    private static final int WIDTH = 70;
    private static final int ROW_HEIGHT = 14;
    private static final int BODY = 1879048192;
    private static final Pattern DESCRIPTION_LINE = Pattern.compile("\\b.{1,22}\\b\\W?");
    final Category category;
    int x;
    int y = 35;
    private final Set<Module> expanded = new HashSet<>();

    ModuleWindowDark(Category category, int x) {
        this.category = category;
        this.x = x;
    }

    boolean headerAt(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + WIDTH && mouseY >= y - 10 && mouseY < y;
    }

    void draw(FontRenderer font, List<Module> modules, int mouseX, int mouseY) {
        Gui.drawRect(x, y - 10, x + WIDTH, y, headerAt(mouseX, mouseY) ? -1877995504 : -1875890128);
        font.drawStringWithShadow(category.title, x + WIDTH / 2 - font.getStringWidth(category.title) / 2, y - 9, 7384992);
        Row hovered = null;
        for (Row row : rows(modules)) {
            boolean over = row.contains(mouseX, mouseY);
            Gui.drawRect(x, row.y, x + WIDTH, row.y + ROW_HEIGHT, over && row.moduleRow ? 1882206320 : BODY);
            String text;
            int color = -1;
            if (row.moduleRow) {
                text = row.module.name;
                color = row.module.enabled() ? 7401440 : 12632256;
                boolean open = expanded.contains(row.module);
                Gui.drawRect(x + WIDTH - (open ? 2 : 1), row.y, x + WIDTH, row.y + ROW_HEIGHT,
                        open ? -1619984400 : 1601241072);
                if (over) hovered = row;
            } else if (row.setting == null) {
                String key = row.module.key == Keyboard.KEY_NONE ? "NONE" : Keyboard.getKeyName(row.module.key);
                text = "Bind: " + key + (over ? "..." : "");
                color = over ? 13616079 : 13623503;
            } else if (row.setting instanceof Setting.Toggle) {
                Setting.Toggle toggle = (Setting.Toggle) row.setting;
                text = (toggle.enabled ? "\u00a7a" : "\u00a7c") + toggle.name;
            } else {
                text = row.setting.name + row.setting.save();
                if (row.setting instanceof Setting.Slider) {
                    Setting.Slider slider = (Setting.Slider) row.setting;
                    int fill = (int) (WIDTH * (slider.get() - slider.min) / (slider.max - slider.min));
                    Gui.drawRect(x, row.y, x + fill, row.y + ROW_HEIGHT, -265256800);
                }
            }
            if (!row.moduleRow) Gui.drawRect(x + WIDTH - 1, row.y, x + WIDTH, row.y + ROW_HEIGHT, -1619984400);
            font.drawStringWithShadow(font.trimStringToWidth(text, WIDTH - 3), x + 2, row.y + 3, color);
        }
        if (hovered != null) drawDescription(font, hovered);
    }

    private void drawDescription(FontRenderer font, Row hovered) {
        List<String> lines = new ArrayList<>();
        Matcher matcher = DESCRIPTION_LINE.matcher(hovered.module.description);
        while (matcher.find()) lines.add(matcher.group());
        int top = hovered.y - lines.size() * 10;
        for (String line : lines) {
            Gui.drawRect(x + WIDTH + 3, top - 1, x + WIDTH + 6 + font.getStringWidth(line.trim()), top + 9, -1879048144);
            font.drawStringWithShadow(line, x + WIDTH + 5, top, -1);
            top += 10;
        }
    }

    Setting.Slider click(List<Module> modules, int mouseX, int mouseY, int button) {
        Row row = rowAt(modules, mouseX, mouseY);
        if (row == null) return null;
        if (row.moduleRow) {
            if (button == 0) row.module.toggle();
            if (button == 1 && !expanded.add(row.module)) expanded.remove(row.module);
        } else if (button == 0) {
            if (row.setting instanceof Setting.Toggle) {
                Setting.Toggle toggle = (Setting.Toggle) row.setting;
                toggle.enabled = !toggle.enabled;
            } else if (row.setting instanceof Setting.Mode) {
                ((Setting.Mode) row.setting).next();
            } else if (row.setting instanceof Setting.Slider) {
                return (Setting.Slider) row.setting;
            }
        }
        return null;
    }

    boolean bind(List<Module> modules, int mouseX, int mouseY, int key) {
        Row row = rowAt(modules, mouseX, mouseY);
        if (row == null || row.moduleRow || row.setting != null) return false;
        row.module.key = key == Keyboard.KEY_DELETE || key == Keyboard.KEY_ESCAPE ? Keyboard.KEY_NONE : key;
        return true;
    }

    void moveSlider(Setting.Slider slider, int mouseX) {
        slider.set(slider.min + (slider.max - slider.min) * (mouseX - x) / WIDTH);
    }

    private Row rowAt(List<Module> modules, int mouseX, int mouseY) {
        for (Row row : rows(modules)) {
            if (row.contains(mouseX, mouseY)) return row;
        }
        return null;
    }

    private List<Row> rows(List<Module> modules) {
        List<Row> rows = new ArrayList<>();
        int top = y;
        for (Module module : modules) {
            if (module.category != category) continue;
            rows.add(new Row(module, null, top, true));
            top += ROW_HEIGHT;
            if (expanded.contains(module)) {
                for (Setting setting : module.settings()) {
                    rows.add(new Row(module, setting, top, false));
                    top += ROW_HEIGHT;
                }
                rows.add(new Row(module, null, top, false));
                top += ROW_HEIGHT;
            }
        }
        return rows;
    }

    private final class Row {
        private final Module module;
        private final Setting setting;
        private final int y;
        private final boolean moduleRow;

        private Row(Module module, Setting setting, int y, boolean moduleRow) {
            this.module = module;
            this.setting = setting;
            this.y = y;
            this.moduleRow = moduleRow;
        }

        private boolean contains(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + WIDTH && mouseY >= y && mouseY < y + ROW_HEIGHT;
        }
    }
}
