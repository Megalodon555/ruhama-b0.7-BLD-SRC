package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumHand;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class Aura extends Module {
    private final Setting.Toggle weapons = setting(new Setting.Toggle("WeaponFilter", true));
    private final Setting.Toggle cooldown = setting(new Setting.Toggle("1.9 Delay", true));
    private final Setting.Toggle throughWalls = setting(new Setting.Toggle("Thru Walls", true));
    private final Setting.Slider range = setting(new Setting.Slider("Range: ", 0, 6, 4.5, 2));
    private final Setting.Slider clicks = setting(new Setting.Slider("CPS: ", 0, 20, 8, 0));
    private final Set<String> friends = new HashSet<>();
    private final Path friendsFile;
    private int ticks;

    public Aura(Path directory) {
        super("Aura", Category.COMBAT, "Attacks Players");
        friendsFile = directory.resolve("friends.txt");
    }

    @Override
    protected void onEnable() {
        ticks = 0;
        friends.clear();
        if (Files.isRegularFile(friendsFile)) {
            try {
                for (String name : Files.readAllLines(friendsFile, StandardCharsets.UTF_8)) {
                    if (!name.trim().isEmpty()) friends.add(name.trim().toLowerCase(Locale.ROOT));
                }
            } catch (IOException error) {
                org.apache.logging.log4j.LogManager.getLogger("Ruhama").warn("Could not read the Aura friend list", error);
                toggle();
            }
        }
    }

    @Override
    protected void onTick() {
        ticks++;
        if (mc.currentScreen != null || mc.player.isSpectator() || clicks.get() <= 0) return;
        Item held = mc.player.getHeldItemMainhand().getItem();
        if (weapons.enabled && !(held instanceof ItemSword) && !(held instanceof ItemAxe)) return;
        if (ticks <= Math.round(20.0 / clicks.get()) || (cooldown.enabled && mc.player.getCooledAttackStrength(0) < 1)) return;
        for (EntityPlayer other : mc.world.playerEntities) {
            if (other == mc.player || other == mc.player.getRidingEntity() || other == mc.getRenderViewEntity()
                    || !other.isEntityAlive() || other.isSpectator() || mc.player.getDistance(other) > range.get()
                    || friends.contains(other.getName().toLowerCase(Locale.ROOT))
                    || (!throughWalls.enabled && !mc.player.canEntityBeSeen(other))) continue;
            mc.playerController.attackEntity(mc.player, other);
            mc.player.swingArm(EnumHand.MAIN_HAND);
            ticks = 0;
            return;
        }
    }
}
