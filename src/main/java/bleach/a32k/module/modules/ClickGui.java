package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.ModuleManager;
import org.lwjgl.input.Keyboard;

public final class ClickGui extends Module {
    private final ModuleManager manager;

    public ClickGui(ModuleManager manager) {
        super("ClickGui", Category.RENDER, "Clickgui");
        this.manager = manager;
        key = Keyboard.KEY_RSHIFT;
    }

    @Override public void toggle() { manager.openGui(); }
}
