package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

public final class HopperNuker extends Module {
    private WorldClient world;
    private BlockPos target;
    private int oldSlot;
    private int miningSlot;

    public HopperNuker() { super("HopperNuker", Category.COMBAT, "Nukes Hoppers Arond you"); }

    @Override
    protected void onTick() {
        if (world != mc.world) {
            target = null;
            world = mc.world;
        }
        if (mc.currentScreen != null || mc.player.isSpectator()) {
            stopBreaking();
            return;
        }
        if (target != null) {
            RayTraceResult ray = visibleHopper(target);
            if (ray == null || mc.player.inventory.currentItem != miningSlot) {
                stopBreaking();
            } else if (mc.playerController.onPlayerDamageBlock(target, ray.sideHit)) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            }
            return;
        }
        BlockPos center = mc.player.getPosition();
        for (BlockPos pos : BlockPos.getAllInBoxMutable(center.add(-4, -4, -4), center.add(4, 4, 4))) {
            RayTraceResult ray = visibleHopper(pos);
            if (ray == null) continue;
            oldSlot = mc.player.inventory.currentItem;
            miningSlot = oldSlot;
            for (int slot = 0; slot < 9; slot++) {
                if (mc.player.inventory.getStackInSlot(slot).getItem() instanceof ItemPickaxe) miningSlot = slot;
            }
            mc.player.inventory.currentItem = miningSlot;
            if (mc.playerController.clickBlock(pos, ray.sideHit)) {
                target = pos.toImmutable();
                mc.player.swingArm(EnumHand.MAIN_HAND);
            } else {
                mc.player.inventory.currentItem = oldSlot;
            }
            return;
        }
    }

    private RayTraceResult visibleHopper(BlockPos pos) {
        if (!mc.world.isBlockLoaded(pos) || !(mc.world.getBlockState(pos).getBlock() instanceof BlockHopper)
                || !(mc.world.getBlockState(pos.up()).getBlock() instanceof BlockShulkerBox)) return null;
        Vec3d eyes = mc.player.getPositionEyes(1);
        Vec3d point = new Vec3d(pos).addVector(0.5, 0.5, 0.5);
        double reach = mc.playerController.getBlockReachDistance();
        if (eyes.squareDistanceTo(point) > reach * reach) return null;
        RayTraceResult ray = mc.world.rayTraceBlocks(eyes, point);
        return ray != null && pos.equals(ray.getBlockPos()) ? ray : null;
    }

    @Override protected void onDisable() { stopBreaking(); }

    private void stopBreaking() {
        if (target != null && mc.world == world && mc.player != null && mc.playerController != null) {
            mc.playerController.resetBlockRemoving();
            if (mc.player.inventory.currentItem == miningSlot) mc.player.inventory.currentItem = oldSlot;
        }
        target = null;
    }
}
