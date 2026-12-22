package bleach.a32k.module;

public enum Category {
    COMBAT("Combat"), RENDER("Render"), MISC("Misc"), EXPLOITS("Exploits");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
