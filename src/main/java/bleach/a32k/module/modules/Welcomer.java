package bleach.a32k.module.modules;

import bleach.a32k.gui.TextWindow;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;

import java.awt.Color;

public final class Welcomer extends Module {
    private final Setting.Slider red = setting(new Setting.Slider("Text R: ", 0, 255, 235, 0));
    private final Setting.Slider green = setting(new Setting.Slider("Text G: ", 0, 255, 235, 0));
    private final Setting.Slider blue = setting(new Setting.Slider("Text B: ", 0, 255, 235, 0));
    private final Setting.Toggle shadow = setting(new Setting.Toggle("Shadow", false));
    private final TextWindow window = window(50, 48, "Welcomer");

    public Welcomer() { super("Welcomer", Category.RENDER, "Welcomes you"); }

    @Override
    protected void onOverlay() {
        window.clear();
        int color = new Color((int) red.get(), (int) green.get(), (int) blue.get()).getRGB();
        window.add("Hello " + mc.player.getName() + " :^)", color, shadow.enabled);
    }
}
