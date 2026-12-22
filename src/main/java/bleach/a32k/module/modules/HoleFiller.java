package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

public final class HoleFiller extends Module {
    private final Setting.Slider radius = setting(new Setting.Slider("Radius: ", 1, 5, 3, 2));
    private final Setting.Slider range = setting(new Setting.Slider("Range: ", 1, 10, 5, 2));

    public HoleFiller() { super("HoleFiller", Category.COMBAT, "Fills holes that other people can jump into"); }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        int obsidian = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.OBSIDIAN), -1);
        if (obsidian < 0) return;
        int extent = (int) Math.ceil(radius.get());
        double scanSquared = radius.get() * radius.get();
        double rangeSquared = range.get() * range.get();
        for (EntityPlayer player : mc.world.playerEntities) {
            if (player == mc.player || player.isDead || player.isSpectator() || mc.player.getDistanceSq(player) > rangeSquared) continue;
            BlockPos center = player.getPosition();
            for (BlockPos target : BlockPos.getAllInBoxMutable(center.add(-extent, -extent, -extent), center.add(extent, extent, extent))) {
                if (center.distanceSq(target) > scanSquared || !isHole(target)) continue;
                if (BlockPlacement.place(mc, target, obsidian)) return;
            }
        }
    }

    private boolean isHole(BlockPos pos) {
        if (!mc.world.isBlockLoaded(pos) || !mc.world.isAirBlock(pos) || !mc.world.isAirBlock(pos.up())
                || !mc.world.isAirBlock(pos.up(2)) || !mc.world.getBlockState(pos.down()).getMaterial().isSolid()) return false;
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (!mc.world.getBlockState(pos.offset(side)).getMaterial().isSolid()) return false;
        }
        return true;
    }
}
