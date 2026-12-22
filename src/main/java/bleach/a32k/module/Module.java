package bleach.a32k.module;

import bleach.a32k.gui.TextWindow;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected final Minecraft mc = Minecraft.getMinecraft();
    public final String name;
    public final Category category;
    public final String description;
    private final List<Setting> settings = new ArrayList<>();
    private final List<TextWindow> windows = new ArrayList<>();
    private boolean enabled;
    public int key;
    boolean keyHeld;

    protected Module(String name, Category category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    protected final <T extends Setting> T setting(T setting) {
        settings.add(setting);
        return setting;
    }

    protected final TextWindow window(int x, int y, String title) {
        TextWindow window = new TextWindow(x, y, title);
        windows.add(window);
        return window;
    }

    public final List<Setting> settings() { return Collections.unmodifiableList(settings); }
    public final List<TextWindow> windows() { return Collections.unmodifiableList(windows); }
    public final boolean enabled() { return enabled; }
    public void toggle() { setEnabled(!enabled); }

    final void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) onEnable();
            else onDisable();
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onTick() {}
    protected void onOverlay() {}
    protected void onRender(float partialTicks) {}
}
