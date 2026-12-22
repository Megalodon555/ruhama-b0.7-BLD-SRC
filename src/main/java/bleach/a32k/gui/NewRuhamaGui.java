package bleach.a32k.gui;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.ModuleManager;
import bleach.a32k.module.Setting;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.Properties;

public final class NewRuhamaGui extends GuiScreen {
    private final ModuleManager manager;
    private final ModuleWindowDark[] tabs = {
            new ModuleWindowDark(Category.COMBAT, 30),
            new ModuleWindowDark(Category.RENDER, 105),
            new ModuleWindowDark(Category.MISC, 180),
            new ModuleWindowDark(Category.EXPLOITS, 255)
    };
    private int mouseX;
    private int mouseY;
    private int dragOffsetX;
    private int dragOffsetY;
    private ModuleWindowDark draggedTab;
    private TextWindow draggedWindow;
    private ModuleWindowDark sliderTab;
    private Setting.Slider slider;

    public NewRuhamaGui(ModuleManager manager) {
        this.manager = manager;
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        fontRenderer.drawStringWithShadow("Ruhama Client", 2, 2, 3166352);
        for (ModuleWindowDark tab : tabs) tab.draw(fontRenderer, manager.modules(), mouseX, mouseY);
        for (Module module : manager.modules()) {
            if (!module.enabled()) continue;
            for (TextWindow window : module.windows()) window.draw(mouseX, mouseY, true);
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button);
        if (button == 0) {
            for (Module module : manager.modules()) {
                if (!module.enabled()) continue;
                for (TextWindow window : module.windows()) {
                    if (window.contains(x, y)) {
                        draggedWindow = window;
                        dragOffsetX = x - window.x;
                        dragOffsetY = y - window.y;
                        return;
                    }
                }
            }
        }
        for (ModuleWindowDark tab : tabs) {
            if (button == 0 && tab.headerAt(x, y)) {
                draggedTab = tab;
                dragOffsetX = x - tab.x;
                dragOffsetY = y - tab.y;
                return;
            }
            Setting.Slider clicked = tab.click(manager.modules(), x, y, button);
            if (clicked != null) {
                slider = clicked;
                sliderTab = tab;
                tab.moveSlider(slider, x);
                return;
            }
        }
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (button != 0) return;
        if (draggedTab != null) {
            draggedTab.x = x - dragOffsetX;
            draggedTab.y = y - dragOffsetY;
        }
        if (draggedWindow != null) {
            draggedWindow.x = x - dragOffsetX;
            draggedWindow.y = y - dragOffsetY;
        }
        if (sliderTab != null) sliderTab.moveSlider(slider, x);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (state == 0) clearDrag();
    }

    @Override
    protected void keyTyped(char character, int key) throws IOException {
        for (ModuleWindowDark tab : tabs) {
            if (tab.bind(manager.modules(), mouseX, mouseY, key)) {
                if (key == org.lwjgl.input.Keyboard.KEY_ESCAPE) super.keyTyped(character, key);
                return;
            }
        }
        super.keyTyped(character, key);
    }

    private void clearDrag() {
        draggedTab = null;
        draggedWindow = null;
        sliderTab = null;
        slider = null;
    }

    @Override
    public void onGuiClosed() {
        clearDrag();
        manager.save();
    }

    public void load(Properties values) {
        for (ModuleWindowDark tab : tabs) {
            tab.x = ModuleManager.integer(values, tab.category.name() + ".x", tab.x);
            tab.y = ModuleManager.integer(values, tab.category.name() + ".y", tab.y);
        }
    }

    public void save(Properties values) {
        for (ModuleWindowDark tab : tabs) {
            values.setProperty(tab.category.name() + ".x", Integer.toString(tab.x));
            values.setProperty(tab.category.name() + ".y", Integer.toString(tab.y));
        }
    }
}
