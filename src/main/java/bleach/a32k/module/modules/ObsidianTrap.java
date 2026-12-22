package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;

public final class ObsidianTrap extends Module {
    public ObsidianTrap() { super("ObsidianTrap", Category.COMBAT, "Boxes players in a obsidian box"); }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        int slot = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.OBSIDIAN), -1);
        if (slot < 0) return;
        EntityPlayer closest = null;
        double closestDistance = 16.0;
        for (EntityPlayer player : mc.world.playerEntities) {
            double distance = mc.player.getDistanceSq(player);
            if (player == mc.player || !player.isEntityAlive() || player.isSpectator()
                    || player.getName().startsWith("Body #") || distance >= closestDistance) continue;
            closest = player;
            closestDistance = distance;
        }
        if (closest == null) return;
        BlockPos feet = new BlockPos(closest.getPositionVector());
        BlockPos head = feet.up();
        BlockPos roof = head.up();
        BlockPos[] positions = {
                feet.east(), feet.south(), feet.west(), feet.north(),
                head.east(), head.south(), head.west(), head.north(),
                roof.east(), roof
        };
        for (BlockPos position : positions) BlockPlacement.place(mc, position, slot);
    }
}
