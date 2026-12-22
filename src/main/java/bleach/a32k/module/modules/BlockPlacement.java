package bleach.a32k.module.modules;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class BlockPlacement {
    private BlockPlacement() {}

    static int hotbarSlot(Minecraft mc, Item wanted, int metadata) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(slot);
            if (stack.getItem() == wanted && (metadata < 0 || stack.getMetadata() == metadata)) return slot;
        }
        return -1;
    }

    static boolean place(Minecraft mc, BlockPos target, int slot) {
        if (slot < 0 || !mc.world.isBlockLoaded(target)
                || !mc.world.getBlockState(target).getBlock().isReplaceable(mc.world, target)) return false;
        ItemStack stack = mc.player.inventory.getStackInSlot(slot);
        if (stack.getItem() != Items.SKULL) {
            Block block = Block.getBlockFromItem(stack.getItem());
            if (!mc.world.mayPlace(block, target, false, EnumFacing.UP, mc.player)) return false;
        }
        Vec3d eyes = mc.player.getPositionEyes(1);
        int previous = mc.player.inventory.currentItem;
        double reach = mc.playerController.getBlockReachDistance();
        try {
            for (EnumFacing side : EnumFacing.values()) {
                BlockPos support = target.offset(side);
                if (!isSupport(mc.world, support)) continue;
                EnumFacing face = side.getOpposite();
                Vec3d hit = new Vec3d(support).addVector(
                        0.5 + face.getFrontOffsetX() * 0.5,
                        0.5 + face.getFrontOffsetY() * 0.5,
                        0.5 + face.getFrontOffsetZ() * 0.5);
                if (eyes.squareDistanceTo(hit) > reach * reach) continue;
                mc.player.inventory.currentItem = slot;
                EnumActionResult result = mc.playerController.processRightClickBlock(
                        mc.player, mc.world, support, face, hit, EnumHand.MAIN_HAND);
                if (result == EnumActionResult.SUCCESS) {
                    mc.player.swingArm(EnumHand.MAIN_HAND);
                    return true;
                }
            }
            return false;
        } finally {
            mc.player.inventory.currentItem = previous;
        }
    }

    static boolean isSupport(WorldClient world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return world.isBlockLoaded(pos) && state.getMaterial().isSolid() && !state.getBlock().hasTileEntity(state);
    }

    static void use(Minecraft mc, BlockPos position, EnumFacing face, int slot) {
        Vec3d hit = new Vec3d(position).addVector(
                0.5 + face.getFrontOffsetX() * 0.5,
                0.5 + face.getFrontOffsetY() * 0.5,
                0.5 + face.getFrontOffsetZ() * 0.5);
        double reach = mc.playerController.getBlockReachDistance();
        if (mc.player.getPositionEyes(1).squareDistanceTo(hit) > reach * reach) return;
        int previous = mc.player.inventory.currentItem;
        try {
            mc.player.inventory.currentItem = slot;
            if (mc.playerController.processRightClickBlock(mc.player, mc.world, position, face, hit,
                    EnumHand.MAIN_HAND) == EnumActionResult.SUCCESS) mc.player.swingArm(EnumHand.MAIN_HAND);
        } finally {
            mc.player.inventory.currentItem = previous;
        }
    }
}
