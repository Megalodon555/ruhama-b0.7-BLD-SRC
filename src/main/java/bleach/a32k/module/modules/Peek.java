package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public final class Peek extends Module {
    private final Setting.Toggle maps = setting(new Setting.Toggle("Map", true));
    private final Setting.Toggle books = setting(new Setting.Toggle("Book", true));

    public Peek() { super("Peek", Category.MISC, "Shows content of stuff"); }

    @SubscribeEvent
    public void tooltip(RenderTooltipEvent.PostText event) {
        if (!enabled() || mc.world == null) return;
        ItemStack stack = event.getStack();
        int x = event.getX();
        int y = event.getY() + event.getHeight() + 6;
        if (maps.enabled && stack.getItem() instanceof ItemMap) {
            MapData map = ((ItemMap) stack.getItem()).getMapData(stack, mc.world);
            if (map != null) drawMap(map, x, y);
        } else if (books.enabled && (stack.getItem() == Items.WRITABLE_BOOK || stack.getItem() == Items.WRITTEN_BOOK)) {
            drawBook(stack, x, y, event.getFontRenderer());
        } else if (stack.getItem() instanceof ItemBlock
                && ((ItemBlock) stack.getItem()).getBlock() instanceof BlockShulkerBox) {
            drawShulker(stack, x, y, event.getFontRenderer());
        }
    }

    private void drawMap(MapData map, int x, int y) {
        ScaledResolution size = new ScaledResolution(mc);
        x = Math.max(0, Math.min(x, size.getScaledWidth() - 64));
        y = Math.max(0, Math.min(y, size.getScaledHeight() - 64));
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, 400);
            GlStateManager.scale(0.5, 0.5, 1);
            mc.entityRenderer.getMapItemRenderer().renderMap(map, false);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private void drawBook(ItemStack stack, int x, int y, FontRenderer font) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return;
        NBTTagList pages = tag.getTagList("pages", Constants.NBT.TAG_STRING);
        if (pages.tagCount() == 0) return;
        String first = pages.getStringTagAt(0);
        if (stack.getItem() == Items.WRITTEN_BOOK) {
            try {
                ITextComponent component = ITextComponent.Serializer.jsonToComponent(first);
                if (component != null) first = component.getFormattedText();
            } catch (com.google.gson.JsonParseException ignored) {
            }
        }
        List<String> lines = font.listFormattedStringToWidth(first, 136);
        drawLines(lines.subList(0, Math.min(lines.size(), 8)), x, y, font);
    }

    private void drawShulker(ItemStack stack, int x, int y, FontRenderer font) {
        NBTTagCompound tag = stack.getSubCompound("BlockEntityTag");
        if (tag == null) return;
        NBTTagList items = tag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < items.tagCount() && i < 27; i++) {
            ItemStack item = new ItemStack(items.getCompoundTagAt(i));
            if (!item.isEmpty()) lines.add(font.trimStringToWidth(item.getCount() + " x " + item.getDisplayName(), 136));
        }
        drawLines(lines, x, y, font);
    }

    private void drawLines(List<String> lines, int x, int y, FontRenderer font) {
        ScaledResolution size = new ScaledResolution(mc);
        int width = 0;
        for (String line : lines) width = Math.max(width, font.getStringWidth(line));
        int count = Math.min(lines.size(), Math.max(0, (size.getScaledHeight() - 12) / 10));
        if (count == 0) return;
        int height = count * 10 + 4;
        x = Math.max(0, Math.min(x, size.getScaledWidth() - width - 6));
        y = Math.max(0, Math.min(y, size.getScaledHeight() - height));
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(0, 0, 400);
            Gui.drawRect(x, y, x + width + 6, y + height, 0xe8100010);
            for (int i = 0; i < count; i++) font.drawStringWithShadow(lines.get(i), x + 3, y + 2 + i * 10, -1);
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
