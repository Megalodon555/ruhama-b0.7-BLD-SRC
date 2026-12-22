package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

public final class DispenserAura extends Module {
    private final Setting.Mode mode = setting(new Setting.Mode("Mode: ", "Block", "Mine"));
    private BlockPos mining;

    public DispenserAura() { super("DispenserAura", Category.COMBAT, "Tries to block dispenser 32ks"); }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        boolean placing = "Block".equals(mode.save());
        double limit = placing ? 4.5 : 5.5;
        for (TileEntity tile : mc.world.loadedTileEntityList) {
            if (!(tile instanceof TileEntityDispenser)) continue;
            BlockPos pos = tile.getPos();
            Vec3d center = new Vec3d(pos).addVector(0.5, 0.5, 0.5);
            if (mc.player.getPositionVector().squareDistanceTo(center) > limit * limit) continue;
            IBlockState state = mc.world.getBlockState(pos);
            if (state.getBlock() != Blocks.DISPENSER) continue;
            if (placing) {
                int slot = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.OBSIDIAN), -1);
                BlockPlacement.place(mc, pos.offset(state.getValue(BlockDispenser.FACING)), slot);
            } else {
                Vec3d eyes = mc.player.getPositionEyes(1);
                double reach = mc.playerController.getBlockReachDistance();
                if (eyes.squareDistanceTo(center) > reach * reach) continue;
                RayTraceResult ray = mc.world.rayTraceBlocks(eyes, center);
                if (ray == null || !pos.equals(ray.getBlockPos())) continue;
                boolean hit = pos.equals(mining) ? mc.playerController.onPlayerDamageBlock(pos, ray.sideHit)
                        : mc.playerController.clickBlock(pos, ray.sideHit);
                if (hit) {
                    mining = pos;
                    mc.player.swingArm(EnumHand.MAIN_HAND);
                }
            }
            return;
        }
    }

    @Override
    protected void onDisable() {
        if (mining != null && mc.playerController != null) mc.playerController.resetBlockRemoving();
        mining = null;
    }
}
