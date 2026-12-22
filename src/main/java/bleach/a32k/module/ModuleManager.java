package bleach.a32k.module;

import bleach.a32k.gui.NewRuhamaGui;
import bleach.a32k.gui.TextWindow;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public final class ModuleManager {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final List<Module> modules = new ArrayList<>();
    private final Path config;
    private final Path legacy;
    private final Logger logger;
    private final NewRuhamaGui screen;

    public ModuleManager(Path config, Path legacy, Logger logger) {
        this.config = config;
        this.legacy = legacy;
        this.logger = logger;
        this.screen = new NewRuhamaGui(this);
    }

    public void register(Module module) { modules.add(module); }
    public List<Module> modules() { return Collections.unmodifiableList(modules); }
    public void openGui() {
        if (mc.currentScreen != screen) mc.displayGuiScreen(screen);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        for (Module module : modules) {
            boolean pressed = module.key > 0 && module.key < Keyboard.KEYBOARD_SIZE
                    && Keyboard.isCreated() && Keyboard.isKeyDown(module.key);
            boolean toggle = pressed && !module.keyHeld && mc.currentScreen == null;
            module.keyHeld = pressed;
            if (toggle) {
                module.toggle();
                save();
            }
            if (module.enabled() && mc.player != null && mc.world != null) module.onTick();
        }
    }

    @SubscribeEvent
    public void overlay(RenderGameOverlayEvent.Text event) {
        if (mc.player == null || mc.world == null || mc.gameSettings.hideGUI) return;
        for (Module module : modules) {
            if (!module.enabled()) continue;
            module.onOverlay();
            if (mc.currentScreen != screen) {
                for (TextWindow window : module.windows()) window.draw(-1, -1, false);
            }
        }
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        if (mc.player == null || mc.world == null) return;
        for (Module module : modules) {
            if (module.enabled()) module.onRender(event.getPartialTicks());
        }
    }

    public void load() {
        Properties values = new Properties();
        try {
            if (Files.isRegularFile(config)) {
                try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                    values.load(reader);
                }
            } else {
                values.putAll(new LegacyConfig(legacy).read(modules));
            }
            for (Module module : modules) {
                int key = integer(values, module.name + ".key", module.key);
                if (key >= 0 && key < Keyboard.KEYBOARD_SIZE) module.key = key;
                for (Setting setting : module.settings()) {
                    String value = values.getProperty(module.name + ".setting." + setting.name);
                    if (value != null) setting.load(value);
                }
                for (TextWindow window : module.windows()) {
                    String prefix = module.name + "." + window.title;
                    window.x = integer(values, prefix + ".x", window.x);
                    window.y = integer(values, prefix + ".y", window.y);
                }
                module.setEnabled(Boolean.parseBoolean(values.getProperty(module.name + ".enabled", "false")));
            }
            screen.load(values);
        } catch (IOException | IllegalArgumentException error) {
            logger.warn("Could not read Ruhama configuration", error);
        }
    }

    public void save() {
        Properties values = new Properties();
        for (Module module : modules) {
            values.setProperty(module.name + ".enabled", Boolean.toString(module.enabled()));
            values.setProperty(module.name + ".key", Integer.toString(module.key));
            for (Setting setting : module.settings()) {
                values.setProperty(module.name + ".setting." + setting.name, setting.save());
            }
            for (TextWindow window : module.windows()) {
                String prefix = module.name + "." + window.title;
                values.setProperty(prefix + ".x", Integer.toString(window.x));
                values.setProperty(prefix + ".y", Integer.toString(window.y));
            }
        }
        screen.save(values);
        Path temporary = config.resolveSibling(config.getFileName() + ".tmp");
        try {
            Files.createDirectories(config.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                values.store(writer, "Ruhama reconstruction");
            }
            Files.move(temporary, config, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            logger.warn("Could not save Ruhama configuration", error);
        }
    }

    public static int integer(Properties values, String name, int fallback) {
        try {
            return Integer.parseInt(values.getProperty(name, Integer.toString(fallback)));
        } catch (NumberFormatException error) {
            return fallback;
        }
    }
}
