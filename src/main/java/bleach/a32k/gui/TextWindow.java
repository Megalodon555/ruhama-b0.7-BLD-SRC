package bleach.a32k.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public final class TextWindow {
    public final String title;
    public int x;
    public int y;
    private int width;
    private final List<AdvancedText> lines = new ArrayList<>();

    public TextWindow(int x, int y, String title) {
        this.x = x;
        this.y = y;
        this.title = title;
    }

    public void clear() { lines.clear(); }
    public void add(String text, int color, boolean shadow) { lines.add(new AdvancedText(text, color, shadow)); }

    public boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y - 10 && mouseY < y + 2 + lines.size() * 10;
    }

    public void draw(int mouseX, int mouseY, boolean editing) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        ScaledResolution resolution = new ScaledResolution(mc);
        width = font.getStringWidth(title) + 4;
        for (AdvancedText line : lines) width = Math.max(width, font.getStringWidth(line.text) + 6);
        int height = 2 + lines.size() * 10;
        x = MathHelper.clamp(x, 0, Math.max(0, resolution.getScaledWidth() - width));
        y = MathHelper.clamp(y, 10, Math.max(10, resolution.getScaledHeight() - height));
        int header = editing && contains(mouseX, mouseY) && mouseY < y ? -1877995504 : -1875890128;
        Gui.drawRect(x, y - 10, x + width, y, header);
        Gui.drawRect(x, y, x + width, y + height, 1879048192);
        font.drawStringWithShadow(title, x + width / 2 - font.getStringWidth(title) / 2, y - 9, 7384992);

        int lineY = y + 2;
        int anchor = resolution.getScaledWidth() / 3;
        for (AdvancedText line : lines) {
            int textWidth = font.getStringWidth(line.text);
            int lineX = x + (x < anchor ? 2 : x >= anchor * 2 ? width - textWidth - 2 : (width - textWidth) / 2);
            font.drawString(line.text, lineX, lineY, line.color, line.shadow);
            lineY += 10;
        }
    }

    private static final class AdvancedText {
        private final String text;
        private final int color;
        private final boolean shadow;

        private AdvancedText(String text, int color, boolean shadow) {
            this.text = text;
            this.color = color;
            this.shadow = shadow;
        }
    }
}
