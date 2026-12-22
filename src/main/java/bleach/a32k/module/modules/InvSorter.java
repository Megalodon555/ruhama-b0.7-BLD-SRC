package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.ClientCommandHandler;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class InvSorter extends Module {
    private final Path file;
    private final Logger logger;
    private List<String> hotbar;

    public InvSorter(Path directory, Logger logger) {
        super("InvSorter", Category.MISC, "Sorts your hotbar, use /invsorter command to save");
        this.file = directory.resolve("invsorter.txt");
        this.logger = logger;
    }

    public void registerCommand() {
        ClientCommandHandler.instance.registerCommand(new CommandBase() {
            @Override public String getName() { return "invsorter"; }
            @Override public String getUsage(ICommandSender sender) { return "/invsorter"; }
            @Override public int getRequiredPermissionLevel() { return 0; }
            @Override public void execute(MinecraftServer server, ICommandSender sender, String[] arguments) { saveHotbar(); }
        });
    }

    @Override
    protected void onTick() {
        if (hotbar == null) loadHotbar();
        if (hotbar == null || mc.player.openContainer != mc.player.inventoryContainer
                || !mc.player.inventory.getItemStack().isEmpty()) return;
        for (int index = 0; index < 9; index++) {
            String wanted = hotbar.get(index);
            if (wanted.equals(itemKey(mc.player.inventory.getStackInSlot(index)))) continue;
            if (wanted.equals(Items.AIR.getRegistryName().toString())) {
                if (canMoveIntoMainInventory(mc.player.inventory.getStackInSlot(index))) {
                    mc.playerController.windowClick(mc.player.inventoryContainer.windowId, 36 + index, 0,
                            ClickType.QUICK_MOVE, mc.player);
                    return;
                }
                continue;
            }
            for (int slot = 9; slot < 45; slot++) {
                if (slot >= 36 && wanted.equals(hotbar.get(slot - 36))) continue;
                if (wanted.equals(itemKey(mc.player.inventoryContainer.getSlot(slot).getStack()))) {
                    mc.playerController.windowClick(mc.player.inventoryContainer.windowId, slot, index, ClickType.SWAP, mc.player);
                    return;
                }
            }
        }
        toggle();
    }

    private boolean canMoveIntoMainInventory(ItemStack stack) {
        for (int slot = 9; slot < 36; slot++) {
            ItemStack target = mc.player.inventory.getStackInSlot(slot);
            if (target.isEmpty() || (ItemStack.areItemsEqual(target, stack)
                    && ItemStack.areItemStackTagsEqual(target, stack)
                    && target.getCount() < target.getMaxStackSize())) return true;
        }
        return false;
    }

    @Override
    protected void onEnable() {
        loadHotbar();
        if (hotbar == null && mc.player != null) {
            mc.player.sendMessage(new TextComponentString("No Inventory Saved, Use /invsorter to save your hotbar"));
        }
    }

    private void loadHotbar() {
        if (!Files.isRegularFile(file)) return;
        try {
            List<String> saved = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (saved.size() == 9) hotbar = saved;
        } catch (IOException error) {
            logger.warn("Could not read the hotbar layout", error);
        }
    }

    private void saveHotbar() {
        if (mc.player == null) return;
        List<String> items = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) items.add(itemKey(mc.player.inventory.getStackInSlot(slot)));
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, items, StandardCharsets.UTF_8);
            hotbar = items;
            mc.player.sendMessage(new TextComponentString("Saved Inventory"));
        } catch (IOException error) {
            logger.warn("Could not save the hotbar layout", error);
        }
    }

    private static String itemKey(ItemStack stack) {
        return stack.getItem().getRegistryName().toString();
    }
}
