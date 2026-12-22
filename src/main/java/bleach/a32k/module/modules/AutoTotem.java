package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;

public final class AutoTotem extends Module {
    private final Setting.Toggle offhand = setting(new Setting.Toggle("Offhand", false));
    private final Setting.Toggle hotbar = setting(new Setting.Toggle("Hotbar", true));
    private final Setting.Toggle delay = setting(new Setting.Toggle("Delay", true));
    private final Setting.Slider seconds = setting(new Setting.Slider("Delay: ", 0, 2, 0.25, 3));
    private long lastAttempt;

    public AutoTotem() { super("AutoTotem", Category.COMBAT, "Automatically places totems in yout first slot"); }

    @Override
    protected void onTick() {
        if (mc.player.openContainer != mc.player.inventoryContainer || !mc.player.inventory.getItemStack().isEmpty()) return;
        long now = System.currentTimeMillis();
        if (delay.enabled && now - lastAttempt < seconds.get() * 1000) return;
        lastAttempt = now;
        int window = mc.player.inventoryContainer.windowId;
        if (offhand.enabled && mc.player.getHeldItemOffhand().isEmpty()) {
            for (int slot = 9; slot < 45; slot++) {
                if (mc.player.inventoryContainer.getSlot(slot).getStack().getItem() == Items.TOTEM_OF_UNDYING) {
                    mc.playerController.windowClick(window, slot, 0, ClickType.PICKUP, mc.player);
                    mc.playerController.windowClick(window, 45, 0, ClickType.PICKUP, mc.player);
                    break;
                }
            }
        }
        if (hotbar.enabled && mc.player.inventory.getStackInSlot(0).getItem() != Items.TOTEM_OF_UNDYING) {
            for (int slot = 9; slot < 36; slot++) {
                if (mc.player.inventory.getStackInSlot(slot).getItem() == Items.TOTEM_OF_UNDYING) {
                    mc.playerController.windowClick(window, slot, 0, ClickType.SWAP, mc.player);
                    break;
                }
            }
        }
    }
}
