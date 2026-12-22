package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Surround extends Module {
    private final Setting.Mode mode = setting(new Setting.Mode("Mode: ", "1x1", "2x2", "Smart"));
    private final Setting.Toggle doubleHeight = setting(new Setting.Toggle("2 High", false));

    public Surround() { super("Surround", Category.COMBAT, "Build obsidian around you to protect you from crystals"); }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        int obsidian = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.OBSIDIAN), -1);
        if (obsidian < 0) return;
        int placed = 0;
        for (BlockPos target : targets(mc.player.getPositionVector(), mc.player.width, mode.save(), doubleHeight.enabled)) {
            if (BlockPlacement.place(mc, target, obsidian) && ++placed == 3) break;
        }
    }

    static List<BlockPos> targets(Vec3d feet, float width, String mode, boolean doubleHeight) {
        List<BlockPos> ring;
        if ("Smart".equals(mode)) {
            ring = Arrays.asList(
                    new BlockPos(feet.addVector(0, 0, -width)).north(),
                    new BlockPos(feet.addVector(-width, 0, 0)).west(),
                    new BlockPos(feet.addVector(0, 0, width)).south(),
                    new BlockPos(feet.addVector(width, 0, 0)).east());
        } else {
            BlockPos center = new BlockPos(feet);
            int radius = "2x2".equals(mode) ? 2 : 1;
            ring = Arrays.asList(center.south(radius), center.east(radius), center.north(radius), center.west(radius));
        }
        List<BlockPos> targets = new ArrayList<>(doubleHeight ? 12 : 8);
        for (BlockPos position : ring) {
            targets.add(0, position.down());
            if (doubleHeight) targets.add(0, position.up());
        }
        targets.addAll(ring);
        return targets;
    }
}
