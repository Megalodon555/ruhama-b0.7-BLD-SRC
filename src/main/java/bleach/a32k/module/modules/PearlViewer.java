package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public final class PearlViewer extends Module {
    private final Setting.Toggle chat = setting(new Setting.Toggle("Chat", true));
    private final Setting.Toggle render = setting(new Setting.Toggle("Render", true));
    private final Setting.Slider seconds = setting(new Setting.Slider("Render Time: ", 0, 20, 5, 1));
    private final Setting.Slider thickness = setting(new Setting.Slider("Thick: ", 0, 10, 3.5, 2));
    private final Map<UUID, Trail> trails = new HashMap<>();
    private WorldClient world;

    public PearlViewer() { super("PearlViewer", Category.RENDER, "Shows Where Enderpearls Are Going"); }

    @Override
    protected void onTick() {
        if (world != mc.world) {
            trails.clear();
            world = mc.world;
        }
        long now = System.currentTimeMillis();
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityEnderPearl)) continue;
            UUID id = entity.getUniqueID();
            Trail trail = trails.get(id);
            if (trail == null) {
                trail = new Trail();
                trails.put(id, trail);
                if (chat.enabled) announceThrower(entity);
            }
            trail.points.add(entity.getPositionVector());
            trail.expiresAt = now + (long) (seconds.get() * 1000);
        }
        trails.values().removeIf(trail -> trail.expiresAt < now);
    }

    private void announceThrower(Entity pearl) {
        for (EntityPlayer player : mc.world.playerEntities) {
            if (player != mc.player && player.getDistance(pearl) < 4.0f) {
                mc.player.sendMessage(new TextComponentString(player.getName() + " Threw a pearl"));
                return;
            }
        }
    }

    @Override protected void onDisable() { trails.clear(); world = null; }

    @Override
    protected void onRender(float partialTicks) {
        if (!render.enabled || thickness.get() <= 0 || trails.isEmpty() || mc.world != world) return;
        WorldOverlay.draw(() -> {
            GL11.glLineWidth((float) thickness.get());
            for (Map.Entry<UUID, Trail> entry : trails.entrySet()) {
                Random random = new Random(entry.getKey().hashCode());
                GL11.glColor3d(0.5 + random.nextDouble() / 2, 0.5 + random.nextDouble() / 2, 0.5 + random.nextDouble() / 2);
                GL11.glBegin(GL11.GL_LINE_STRIP);
                for (Vec3d point : entry.getValue().points) GL11.glVertex3d(point.x, point.y, point.z);
                GL11.glEnd();
            }
        });
    }

    private static final class Trail {
        private final List<Vec3d> points = new ArrayList<>();
        private long expiresAt;
    }
}
