package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.text.TextFormatting;

public final class NBTViewer extends Module {
    private final Setting.Toggle mobsOnly = setting(new Setting.Toggle("Mobs Only", false));

    public NBTViewer() {
        super("NBTViewer", Category.MISC, "Shows nbt when hovering over a entity");
    }

    @Override
    protected void onOverlay() {
        Entity entity = mc.objectMouseOver == null ? null : mc.objectMouseOver.entityHit;
        if (entity == null || (mobsOnly.enabled && !(entity instanceof EntityLiving))) return;
        int y = 30;
        boolean light = true;
        for (String line : entity.serializeNBT().toString().split("(?=((\\{)|(?<=\\G.{100})))")) {
            StringBuilder colored = new StringBuilder();
            for (char character : line.toCharArray()) {
                if (character == '{') {
                    light = !light;
                    colored.append(light ? TextFormatting.LIGHT_PURPLE : TextFormatting.DARK_PURPLE);
                } else if (colored.length() == 0) {
                    colored.append(light ? TextFormatting.LIGHT_PURPLE : TextFormatting.DARK_PURPLE);
                }
                colored.append(character);
            }
            mc.fontRenderer.drawStringWithShadow(colored.toString(), 40, y, -1);
            y += 10;
        }
    }
}
