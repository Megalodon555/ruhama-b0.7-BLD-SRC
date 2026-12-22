package bleach.a32k.module.modules;

import bleach.a32k.gui.TextWindow;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.ModuleManager;
import bleach.a32k.module.Setting;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Gui extends Module {
    private final Setting.Slider titleRed = color("Ruhama R: ");
    private final Setting.Slider titleGreen = color("Ruhama G: ");
    private final Setting.Slider titleBlue = color("Ruhama B: ");
    private final Setting.Toggle rainbow = setting(new Setting.Toggle("RainbowList", true));
    private final Setting.Slider listRed = color("List R: ");
    private final Setting.Slider listGreen = color("List G: ");
    private final Setting.Slider listBlue = color("List B: ");
    private final TextWindow window = window(2, 150, "Arraylist");
    private final ModuleManager manager;

    public Gui(ModuleManager manager) {
        super("Gui", Category.RENDER, "The Ingame ruhama gui");
        this.manager = manager;
    }

    private Setting.Slider color(String name) { return setting(new Setting.Slider(name, 0, 255, 235, 0)); }

    @Override
    protected void onOverlay() {
        window.clear();
        window.add("Ruhama Client 0.7", rgb(titleRed, titleGreen, titleBlue), true);
        int phase = (int) (System.currentTimeMillis() / 20L % 510L);
        int blend = Math.min(phase, 510 - phase);
        int listColor = rainbow.enabled ? new Color(255, blend, 255 - blend).getRGB() : rgb(listRed, listGreen, listBlue);
        List<Module> active = new ArrayList<>();
        for (Module module : manager.modules()) if (module != this && module.enabled()) active.add(module);
        active.sort(Comparator.comparingInt((Module module) -> mc.fontRenderer.getStringWidth(module.name)).reversed());
        for (Module module : active) window.add(module.name, listColor, true);
    }

    private int rgb(Setting.Slider red, Setting.Slider green, Setting.Slider blue) {
        return new Color((int) red.get(), (int) green.get(), (int) blue.get()).getRGB();
    }
}
