package bleach.a32k.module.modules;

import bleach.a32k.module.Setting;
import net.minecraft.util.text.TextComponentString;

public final class CrystalAura2 extends CrystalCombat {
    private final Setting.Toggle autoSwitch = setting(new Setting.Toggle("AutoSwitch", true));
    private final Setting.Toggle players = setting(new Setting.Toggle("Players", true));
    private final Setting.Toggle mobs = setting(new Setting.Toggle("Mobs", false));
    private final Setting.Toggle animals = setting(new Setting.Toggle("Animals", false));
    private final Setting.Toggle place = setting(new Setting.Toggle("Place", true));
    private final Setting.Toggle explode = setting(new Setting.Toggle("Explode", true));
    private final Setting.Toggle chat = setting(new Setting.Toggle("Chat Alert", false));
    private final Setting.Toggle antiWeakness = setting(new Setting.Toggle("Anti Weakness", false));
    private final Setting.Toggle slow = setting(new Setting.Toggle("Slow", false));
    private final Setting.Toggle rotate = setting(new Setting.Toggle("Rotate", false));
    private final Setting.Toggle rayTrace = setting(new Setting.Toggle("RayTrace", false));
    private final Setting.Slider range = setting(new Setting.Slider("Range: ", 0, 6, 4.25, 2));

    public CrystalAura2() { super("CrystalAura2", "Crystal Aura 2: electric boogaloo"); }

    @Override
    protected void onTick() {
        updateCrystalCombat(players.enabled, mobs.enabled, animals.enabled, autoSwitch.enabled, place.enabled,
                false, explode.enabled, antiWeakness.enabled, rayTrace.enabled, rotate.enabled, range.get(),
                range.get(), slow.enabled ? 250 : 0, slow.enabled ? 5 : 1, 9);
    }

    @Override protected void onEnable() { alert("AutoCrystal: ON"); }

    @Override
    protected void onDisable() {
        super.onDisable();
        alert("AutoCrystal: OFF");
    }

    private void alert(String message) {
        if (chat.enabled && mc.player != null) mc.player.sendMessage(new TextComponentString(message));
    }
}
