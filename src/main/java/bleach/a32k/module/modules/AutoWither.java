package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public final class AutoWither extends Module {
    private BlockPos origin;
    private EnumFacing axis;
    private WorldClient world;
    private int step;
    private int nextTick;

    public AutoWither() { super("AutoWither", Category.MISC, "Automatically creates a wither"); }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        if (mc.world != world) {
            world = mc.world;
            origin = null;
            step = 0;
        }
        int sand = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.SOUL_SAND), -1);
        int skull = BlockPlacement.hotbarSlot(mc, Items.SKULL, 1);
        if (origin == null) {
            if (sand < 0 || skull < 0 || !findOrigin()) {
                toggle();
                return;
            }
            nextTick = mc.player.ticksExisted;
        }
        if (mc.player.ticksExisted < nextTick) return;
        BlockPos target = shape(origin, axis)[step];
        if (!BlockPlacement.place(mc, target, step < 4 ? sand : skull) || ++step == 7) toggle();
        nextTick = mc.player.ticksExisted + 1;
    }

    private boolean findOrigin() {
        BlockPos player = mc.player.getPosition();
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos base = player.add(x, y, z);
                    if (!BlockPlacement.isSupport(mc.world, base.down())) continue;
                    if (tryAxis(base, EnumFacing.EAST) || tryAxis(base, EnumFacing.SOUTH)) return true;
                }
            }
        }
        return false;
    }

    private boolean tryAxis(BlockPos base, EnumFacing direction) {
        for (BlockPos position : shape(base, direction)) {
            if (!mc.world.isBlockLoaded(position) || !mc.world.isAirBlock(position)
                    || !mc.world.checkNoEntityCollision(new AxisAlignedBB(position))) return false;
        }
        if (!mc.world.isAirBlock(base.offset(direction)) || !mc.world.isAirBlock(base.offset(direction.getOpposite()))) return false;
        origin = base;
        axis = direction;
        return true;
    }

    private BlockPos[] shape(BlockPos base, EnumFacing axis) {
        BlockPos middle = base.up();
        BlockPos left = middle.offset(axis.getOpposite());
        BlockPos right = middle.offset(axis);
        return new BlockPos[] { base, middle, left, right, left.up(), right.up(), middle.up() };
    }

    @Override
    protected void onDisable() {
        origin = null;
        step = 0;
    }
}
