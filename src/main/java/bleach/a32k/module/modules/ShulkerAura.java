package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.client.gui.inventory.GuiShulkerBox;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

public final class ShulkerAura extends Module {
    private final Map<BlockPos, Integer> recentlyOpened = new HashMap<>();
    private WorldClient world;
    private int waitingForScreenUntil;

    public ShulkerAura() { super("ShulkerAura", Category.COMBAT, "Automatically opens shulkers"); }

    @Override
    protected void onTick() {
        if (world != mc.world) {
            world = mc.world;
            recentlyOpened.clear();
            waitingForScreenUntil = -1;
        }
        int tick = mc.player.ticksExisted;
        boolean waiting = tick <= waitingForScreenUntil;
        recentlyOpened.values().removeIf(until -> until < tick);
        if (mc.currentScreen instanceof GuiShulkerBox && waiting) {
            mc.player.closeScreen();
            waitingForScreenUntil = -1;
            return;
        }
        if (mc.currentScreen != null || waiting || mc.player.isSpectator()) return;
        BlockPos center = mc.player.getPosition();
        Vec3d eyes = mc.player.getPositionEyes(1);
        double reach = mc.playerController.getBlockReachDistance();
        for (BlockPos candidate : BlockPos.getAllInBoxMutable(center.add(-4, -4, -4), center.add(4, 4, 4))) {
            if (recentlyOpened.containsKey(candidate) || !mc.world.isBlockLoaded(candidate)
                    || !(mc.world.getBlockState(candidate).getBlock() instanceof BlockShulkerBox)) continue;
            Vec3d hit = new Vec3d(candidate).addVector(0.5, 0.5, 0.5);
            if (eyes.squareDistanceTo(hit) > reach * reach) continue;
            RayTraceResult ray = mc.world.rayTraceBlocks(eyes, hit);
            if (ray == null || !candidate.equals(ray.getBlockPos())) continue;
            recentlyOpened.put(candidate.toImmutable(), tick + 300);
            if (mc.playerController.processRightClickBlock(mc.player, mc.world, candidate, ray.sideHit,
                    ray.hitVec, EnumHand.MAIN_HAND) == EnumActionResult.SUCCESS) {
                waitingForScreenUntil = tick + 20;
                return;
            }
        }
    }

    @Override
    protected void onDisable() {
        recentlyOpened.clear();
        waitingForScreenUntil = -1;
        world = null;
    }
}
