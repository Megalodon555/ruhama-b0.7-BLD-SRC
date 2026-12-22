package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;

public final class ElytraReplace extends Module {
    private static final int CHEST_SLOT = 6;

    public ElytraReplace() { super("ElytraReplace", Category.MISC, "Automatically replaces your elytra when its low"); }

    @Override
    protected void onTick() {
        if (mc.player.openContainer != mc.player.inventoryContainer || !mc.player.inventory.getItemStack().isEmpty()) return;
        ItemStack equipped = mc.player.inventoryContainer.getSlot(CHEST_SLOT).getStack();
        if (equipped.getItem() != Items.ELYTRA || equipped.getMaxDamage() - equipped.getItemDamage() >= 5) return;
        for (int slot = 9; slot < 44; slot++) {
            ItemStack replacement = mc.player.inventoryContainer.getSlot(slot).getStack();
            if (replacement.getItem() != Items.ELYTRA || replacement.getCount() != 1
                    || replacement.getMaxDamage() - replacement.getItemDamage() <= 5) continue;
            int window = mc.player.inventoryContainer.windowId;
            mc.playerController.windowClick(window, CHEST_SLOT, 0, ClickType.PICKUP, mc.player);
            mc.playerController.windowClick(window, slot, 0, ClickType.QUICK_MOVE, mc.player);
            mc.playerController.windowClick(window, slot, 0, ClickType.PICKUP, mc.player);
            return;
        }
    }
}
