package bleach.a32k.module.modules;

import bleach.a32k.module.Setting;

public final class CrystalAura extends CrystalCombat {
    private final Setting.Toggle autoSwitch = setting(new Setting.Toggle("AutoSwitch", true));
    private final Setting.Toggle players = setting(new Setting.Toggle("Players", true));
    private final Setting.Toggle mobs = setting(new Setting.Toggle("Mobs", false));
    private final Setting.Toggle animals = setting(new Setting.Toggle("Animals", false));
    private final Setting.Toggle place = setting(new Setting.Toggle("Place", true));
    private final Setting.Toggle alwaysPlace = setting(new Setting.Toggle("AlwaysPlace", false));
    private final Setting.Slider placeRange = setting(new Setting.Slider("PlaceRange: ", 0, 6, 4.5, 2));
    private final Setting.Slider hitRange = setting(new Setting.Slider("HitRange: ", 0, 6, 4.5, 2));
    private final Setting.Slider delay = setting(new Setting.Slider("PlaceDelay: ", 0, 1000, 50, 2));

    public CrystalAura() { super("CrystalAura", "Attacks Crystals"); }

    @Override
    protected void onTick() {
        updateCrystalCombat(players.enabled, mobs.enabled, animals.enabled, autoSwitch.enabled, place.enabled,
                alwaysPlace.enabled, true, false, false, false, placeRange.get(), hitRange.get(), (long) delay.get(), 1, 7);
    }
}
