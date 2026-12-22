package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleSpell;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public final class StrengthESP extends Module {
    private static final Set<Integer> SPELL_COLORS = new HashSet<>(Arrays.asList(
            0x932423, 0x7B5076, 0x664D69, 0xA8492E, 0xAA582D, 0xB67233,
            0x8A636E, 0x7D6462, 0xB87135, 0x835A72, 0x735A65, 0xB26132));
    private final Map<EntityPlayer, Integer> players = new LinkedHashMap<>();
    private WorldClient world;
    private Field layers;
    private Field x;
    private Field y;
    private Field z;
    private boolean unavailable;

    public StrengthESP() { super("StrengthESP", Category.RENDER, "Shows people with strength (only works with particles on)"); }

    @Override
    protected void onEnable() {
        if (layers != null || unavailable) return;
        try {
            layers = ObfuscationReflectionHelper.findField(ParticleManager.class, "field_78876_b");
            x = ObfuscationReflectionHelper.findField(Particle.class, "field_187126_f");
            y = ObfuscationReflectionHelper.findField(Particle.class, "field_187127_g");
            z = ObfuscationReflectionHelper.findField(Particle.class, "field_187128_h");
        } catch (RuntimeException error) {
            unavailable = true;
            LogManager.getLogger("Ruhama").warn("StrengthESP was unable to resolve the particle fields", error);
        }
    }

    @Override
    protected void onTick() {
        if (world != mc.world) {
            world = mc.world;
            players.clear();
        }
        if (unavailable || mc.currentScreen != null || layers == null) return;
        players.entrySet().removeIf(entry -> entry.getValue() <= mc.player.ticksExisted || !mc.world.playerEntities.contains(entry.getKey()));
        if (mc.world.playerEntities.size() <= 1) return;
        try {
            Queue<?>[][] particles = (Queue<?>[][]) layers.get(mc.effectRenderer);
            int inspected = 0;
            for (Queue<?>[] layer : particles) {
                for (Queue<?> queue : layer) {
                    for (Object value : queue) {
                        if (!(value instanceof ParticleSpell)) continue;
                        if (++inspected > 250) return;
                        Particle particle = (Particle) value;
                        int color = Math.round(particle.getRedColorF() * 255) << 16
                                | Math.round(particle.getGreenColorF() * 255) << 8
                                | Math.round(particle.getBlueColorF() * 255);
                        if (SPELL_COLORS.contains(color)) markPlayer(x.getDouble(particle), y.getDouble(particle), z.getDouble(particle));
                    }
                }
            }
        } catch (ReflectiveOperationException | ClassCastException error) {
            unavailable = true;
            LogManager.getLogger("Ruhama").warn("StrengthESP was unable to read the particle layers", error);
        }
    }

    private void markPlayer(double x, double y, double z) {
        for (EntityPlayer player : mc.world.playerEntities) {
            if (player != mc.player && player.getDistanceSq(x, y, z) < 4.0 && !players.containsKey(player)) {
                players.put(player, mc.player.ticksExisted + 10);
            }
        }
    }

    @Override protected void onDisable() { players.clear(); world = null; }

    @Override
    protected void onOverlay() {
        if (players.isEmpty()) return;
        mc.fontRenderer.drawStringWithShadow("Strength Players: ", 2, 5, 14688288);
        int y = 15;
        for (EntityPlayer player : players.keySet()) {
            mc.fontRenderer.drawStringWithShadow(player.getName(), 2, y, 12591136);
            y += 10;
        }
    }

    @Override
    protected void onRender(float partialTicks) {
        if (players.isEmpty() || mc.world != world) return;
        WorldOverlay.draw(() -> {
            for (EntityPlayer player : players.keySet()) {
                RenderGlobal.drawSelectionBoundingBox(player.getEntityBoundingBox(), 1, 0, 0, 0.3f);
            }
        });
    }
}
