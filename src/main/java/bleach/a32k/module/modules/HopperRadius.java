package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

public final class HopperRadius extends Module {
    private final Setting.Slider red = setting(new Setting.Slider("Red: ", 0, 255, 128, 0));
    private final Setting.Slider green = setting(new Setting.Slider("Green: ", 0, 255, 128, 0));
    private final Setting.Slider blue = setting(new Setting.Slider("Blue: ", 0, 255, 128, 0));
    private final Setting.Toggle fill = setting(new Setting.Toggle("Fill", true));
    private final Setting.Toggle outline = setting(new Setting.Toggle("Outline", true));

    public HopperRadius() { super("HopperRadius", Category.RENDER, "Shows the line around hoppers where they close"); }

    @Override
    protected void onRender(float partialTicks) {
        WorldOverlay.draw(() -> {
            for (TileEntity tile : mc.world.loadedTileEntityList) {
                if (!(tile instanceof TileEntityHopper)) continue;
                if (fill.enabled) drawRing(tile.getPos(), GL11.GL_POLYGON, 0.25);
                if (outline.enabled) drawRing(tile.getPos(), GL11.GL_LINE_LOOP, 0.7);
            }
        });
    }

    private void drawRing(BlockPos position, int mode, double alpha) {
        GL11.glColor4d(red.get() / 255, green.get() / 255, blue.get() / 255, alpha);
        GL11.glBegin(mode);
        for (int degree = 0; degree < 360; degree++) {
            double angle = Math.toRadians(degree);
            GL11.glVertex3d(position.getX() + 0.5 + Math.sin(angle) * 7.35, position.getY(),
                    position.getZ() + 0.5 + Math.cos(angle) * 7.35);
        }
        GL11.glEnd();
    }
}
