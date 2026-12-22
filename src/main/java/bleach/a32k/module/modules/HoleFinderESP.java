package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HoleFinderESP extends Module {
    private final Setting.Slider range = setting(new Setting.Slider("Range: ", 5, 25, 10, 0));
    private final Setting.Mode draw = setting(new Setting.Mode("Draw: ", "Full", "Flat"));
    private final Setting.Toggle rainbow = setting(new Setting.Toggle("Rainbow", true));
    private final Setting.Slider obbyRed = color("Obby-R: ", 100);
    private final Setting.Slider obbyGreen = color("Obby-G: ", 255);
    private final Setting.Slider obbyBlue = color("Obby-B: ", 100);
    private final Setting.Slider bedrockRed = color("Bedrk-R: ", 100);
    private final Setting.Slider bedrockGreen = color("Bedrk-G: ", 100);
    private final Setting.Slider bedrockBlue = color("Bedrk-B: ", 255);
    private final Map<BlockPos, Boolean> holes = new LinkedHashMap<>();

    public HoleFinderESP() { super("HoleFinderESP", Category.RENDER, "Finds Holes In Bedrock/Obsidian"); }

    private Setting.Slider color(String text, int value) { return setting(new Setting.Slider(text, 0, 255, value, 0)); }

    @Override
    protected void onTick() {
        holes.clear();
        int radius = (int) range.get();
        BlockPos center = mc.player.getPosition();
        for (BlockPos floor : BlockPos.getAllInBoxMutable(center.add(-radius, -radius, -radius), center.add(radius, radius, radius))) {
            if (center.distanceSq(floor) > radius * radius || !mc.world.isBlockLoaded(floor)) continue;
            Block bottom = mc.world.getBlockState(floor).getBlock();
            if (bottom != Blocks.OBSIDIAN && bottom != Blocks.BEDROCK) continue;
            BlockPos base = floor.up();
            if (!mc.world.isAirBlock(base) || !mc.world.isAirBlock(base.up())) continue;
            boolean bedrockOnly = bottom == Blocks.BEDROCK;
            boolean enclosed = true;
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                Block wall = mc.world.getBlockState(base.offset(side)).getBlock();
                if (wall != Blocks.OBSIDIAN && wall != Blocks.BEDROCK) {
                    enclosed = false;
                    break;
                }
                bedrockOnly &= wall == Blocks.BEDROCK;
            }
            if (enclosed) holes.put(base, bedrockOnly);
        }
    }

    @Override protected void onDisable() { holes.clear(); }

    @Override
    protected void onRender(float partialTicks) {
        float[] bedrock = rgb(bedrockRed, bedrockGreen, bedrockBlue);
        float[] obsidian = rgb(obbyRed, obbyGreen, obbyBlue);
        float hue = (System.currentTimeMillis() % 6000L) / 6000f;
        float[] rainbowColor = Color.getHSBColor(hue, 0.7f, 1f).getRGBColorComponents(null);
        boolean flat = draw.save().equals("Flat");
        WorldOverlay.draw(() -> {
            for (Map.Entry<BlockPos, Boolean> hole : holes.entrySet()) {
                BlockPos base = hole.getKey();
                AxisAlignedBB box = new AxisAlignedBB(base, base.add(1, flat ? 0 : 1, 1));
                WorldOverlay.box(box, rainbow.enabled ? rainbowColor : hole.getValue() ? bedrock : obsidian);
            }
        });
    }

    private float[] rgb(Setting.Slider red, Setting.Slider green, Setting.Slider blue) {
        return new float[] { (float) red.get() / 255, (float) green.get() / 255, (float) blue.get() / 255 };
    }
}
