package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;

public final class AutoLog extends Module {
    private final Setting.Toggle health = setting(new Setting.Toggle("Health", false));
    private final Setting.Slider healthLimit = setting(new Setting.Slider("Health: ", 0, 20, 5, 0));
    private final Setting.Toggle totems = setting(new Setting.Toggle("Totems", true));
    private final Setting.Slider totemLimit = setting(new Setting.Slider("Totems: ", 0, 6, 0, 0));
    private final Setting.Mode crystals = setting(new Setting.Mode("Crystal: ", "None", "Near", "Near+No Totem", "Near+Health"));
    private final Setting.Slider crystalRange = setting(new Setting.Slider("CrystalRange: ", 0, 8, 4, 2));
    private final Setting.Toggle players = setting(new Setting.Toggle("Nearby Player", false));
    private final Setting.Slider playerRange = setting(new Setting.Slider("Range: ", 0, 100, 20, 1));

    public AutoLog() { super("AutoLog", Category.COMBAT, "Automatically Logs out when ___"); }

    @Override
    protected void onTick() {
        if (mc.isSingleplayer() || mc.player.capabilities.isCreativeMode || mc.getConnection() == null) return;
        float hp = mc.player.getHealth();
        int count = 0;
        for (ItemStack stack : mc.player.inventory.mainInventory) {
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) count += stack.getCount();
        }
        if (mc.player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) count++;
        if (health.enabled && hp <= healthLimit.get()) {
            disconnect("Logged Out At " + hp + " Health");
            return;
        }
        if (totems.enabled && count <= totemLimit.get()) {
            disconnect("Logged Out With " + count + " Totems Left");
            return;
        }
        String crystalMode = crystals.save();
        if ("Near".equals(crystalMode) || ("Near+No Totem".equals(crystalMode) && count <= totemLimit.get())
                || ("Near+Health".equals(crystalMode) && hp <= healthLimit.get())) {
            for (Entity entity : mc.world.loadedEntityList) {
                if (entity instanceof EntityEnderCrystal && mc.player.getDistance(entity) < crystalRange.get()) {
                    disconnect("Logged Out " + mc.player.getDistance(entity) + " Blocks Away From A Crystal");
                    return;
                }
            }
        }
        if (players.enabled) {
            for (EntityPlayer player : mc.world.playerEntities) {
                if (player != mc.player && mc.player.getDistance(player) < playerRange.get()) {
                    disconnect("Logged Out " + mc.player.getDistance(player) + " Blocks Away From A Player (" + player.getName() + ")");
                    return;
                }
            }
        }
    }

    private void disconnect(String message) {
        toggle();
        mc.getConnection().getNetworkManager().closeChannel(new TextComponentString(message));
    }
}
