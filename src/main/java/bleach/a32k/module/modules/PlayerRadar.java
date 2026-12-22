package bleach.a32k.module.modules;

import bleach.a32k.gui.TextWindow;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PlayerRadar extends Module {
    private final Setting.Toggle round = setting(new Setting.Toggle("Round", false));
    private final TextWindow window = window(100, 150, "PlayerRadar");

    public PlayerRadar() { super("PlayerRadar", Category.RENDER, "Shows nearby people"); }

    @Override
    protected void onOverlay() {
        window.clear();
        for (EntityPlayer player : mc.world.playerEntities) {
            if (player == mc.player) continue;
            float health = player.getHealth() + player.getAbsorptionAmount();
            float distance = player.getDistance(mc.player);
            boolean targeted = mc.objectMouseOver != null && mc.objectMouseOver.entityHit == player;
            int color = health > 20 ? 2158832 : MathHelper.hsvToRGB(Math.max(0, health) / 60f, 1, 1);
            String name = player.getName();
            if (player.getHealth() > 0) {
                name = (targeted ? TextFormatting.GOLD : TextFormatting.GRAY) + name + " " + TextFormatting.DARK_GRAY;
            } else {
                name += " ";
            }
            window.add(format(health) + " " + name + format(distance) + "m", color, true);
        }
    }

    private String format(float number) {
        BigDecimal decimal = BigDecimal.valueOf(number).setScale(1, RoundingMode.HALF_UP);
        return round.enabled ? Integer.toString(decimal.intValue()) : decimal.toPlainString();
    }
}
