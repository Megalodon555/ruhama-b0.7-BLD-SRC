package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class TreeAura extends Module {
    private final Setting.Mode mode = setting(new Setting.Mode("Mode: ", "Once", "Repeat"));
    private final Setting.Toggle bonemeal = setting(new Setting.Toggle("Bonemeal", true));
    private final Setting.Toggle freeze = setting(new Setting.Toggle("Freeze", false));
    private final Setting.Toggle large = setting(new Setting.Toggle("2x2", false));
    private final Setting.Slider delay = setting(new Setting.Slider("Delay: ", 0, 40, 10, 0));
    private final Setting.Slider useDelay = setting(new Setting.Slider("Use Delay: ", 0, 10, 0, 0));
    private final Deque<TreeAction> queue = new ArrayDeque<>();
    private WorldClient world;
    private BlockPos origin;
    private Vec3d start;
    private int fertilized;

    public TreeAura() { super("TreeAura", Category.MISC, "teamnotrees is a meme"); }

    @Override
    protected void onEnable() {
        if (mc.world != null && mc.player != null) prepare();
    }

    private void prepare() {
        queue.clear();
        world = mc.world;
        start = mc.player.getPositionVector();
        fertilized = 0;
        origin = null;
        int sapling = saplingSlot();
        if (sapling < 0) {
            finish("No sapling");
            return;
        }
        int soil = soilSlot();
        BlockPos feet = mc.player.getPosition();
        Vec3d ahead = start.add(new Vec3d(0, 0, 2).rotateYaw(-(float) Math.toRadians(mc.player.rotationYaw)));
        BlockPos fallback = null;
        for (int x = -2; x <= (large.enabled ? 1 : 2); x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= (large.enabled ? 1 : 2); z++) {
                    BlockPos cell = feet.add(x, y, z);
                    if (!large.enabled && (Math.abs(Math.abs(ahead.x) - (Math.abs(cell.getX()) + 0.5)) >= 1
                            || Math.abs(Math.abs(ahead.z) - (Math.abs(cell.getZ()) + 0.5)) >= 1)) continue;
                    if (!emptyPlot(cell)) continue;
                    if (plot(cell).stream().allMatch(pos -> isSoil(pos.down()))) {
                        schedule(cell, sapling, soil, false);
                        return;
                    }
                    if (soil >= 0 && plot(cell).stream().allMatch(pos -> mc.world.isAirBlock(pos.down()))
                            && BlockPlacement.isSupport(mc.world, cell.down(2))) fallback = cell;
                }
            }
        }
        if (fallback != null) schedule(fallback, sapling, soil, true);
        else if ("Once".equals(mode.save())) finish("Nowhere to place sapling");
    }

    private boolean emptyPlot(BlockPos cell) {
        for (BlockPos pos : plot(cell)) {
            if (!mc.world.isBlockLoaded(pos) || !mc.world.isAirBlock(pos) || !mc.world.isAirBlock(pos.up())
                    || !mc.world.isAirBlock(pos.up(2))) return false;
        }
        return true;
    }

    private List<BlockPos> plot(BlockPos cell) {
        List<BlockPos> positions = new ArrayList<>();
        positions.add(cell);
        if (large.enabled) {
            positions.add(cell.east());
            positions.add(cell.south());
            positions.add(cell.south().east());
        }
        return positions;
    }

    private boolean isSoil(BlockPos position) {
        Block block = mc.world.getBlockState(position).getBlock();
        return block == Blocks.DIRT || block == Blocks.GRASS;
    }

    private void schedule(BlockPos cell, int sapling, int soil, boolean placeSoil) {
        origin = cell;
        queue.add(new WaitAction((int) delay.get()));
        List<BlockPos> positions = plot(cell);
        if (placeSoil) {
            for (BlockPos pos : positions) queue.add(new PlaceAction(pos.down(), soil));
            if (large.enabled) queue.add(new WaitAction(2));
        }
        for (BlockPos pos : positions) queue.add(new PlaceAction(pos, sapling));
    }

    @Override
    protected void onTick() {
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        if (world != mc.world || origin == null) {
            prepare();
            return;
        }
        if (mc.player.getDistance(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5) > 4.5
                || mc.world.getBlockState(origin).getBlock() == Blocks.LOG
                || mc.world.getBlockState(origin).getBlock() == Blocks.LOG2) {
            nextTree();
            return;
        }
        if (saplingSlot() < 0 && !(mc.world.getBlockState(origin).getBlock() == Blocks.SAPLING && queue.isEmpty())) {
            finish("No sapling");
            return;
        }
        if (queue.isEmpty()) {
            int bone = BlockPlacement.hotbarSlot(mc, Items.DYE, 15);
            if (bonemeal.enabled && bone >= 0 && fertilized < 10 && mc.world.getBlockState(origin).getBlock() == Blocks.SAPLING) {
                queue.add(new BonemealAction(origin, bone));
                fertilized++;
            } else {
                nextTree();
                return;
            }
        }
        TreeAction action = queue.peek();
        if (freeze.enabled && (!(action instanceof WaitAction) || ((WaitAction) action).ticks <= 1)) {
            mc.player.motionX = MathHelper.clamp(start.x - mc.player.posX, -0.1, 0.1);
            mc.player.motionZ = MathHelper.clamp(start.z - mc.player.posZ, -0.1, 0.1);
        }
        if (action.run()) {
            queue.remove();
            if (!(action instanceof WaitAction) && useDelay.get() > 0) queue.addFirst(new WaitAction((int) useDelay.get()));
        }
    }

    private int saplingSlot() {
        Item sapling = Item.getItemFromBlock(Blocks.SAPLING);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(i);
            int species = stack.getMetadata() & 7;
            if (stack.getItem() == sapling && (!large.enabled || species == 1 || species == 3 || species == 5)) return i;
        }
        return -1;
    }

    private int soilSlot() {
        int dirt = BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.DIRT), -1);
        return dirt >= 0 ? dirt : BlockPlacement.hotbarSlot(mc, Item.getItemFromBlock(Blocks.GRASS), -1);
    }

    private void nextTree() {
        if ("Repeat".equals(mode.save())) prepare();
        else toggle();
    }

    private void finish(String message) {
        mc.player.sendMessage(new TextComponentString(message));
        toggle();
    }

    @Override
    protected void onDisable() {
        queue.clear();
        origin = null;
        world = null;
    }

    @Override
    protected void onRender(float partialTicks) {
        if (origin == null || mc.world != world) return;
        int size = large.enabled ? 2 : 1;
        AxisAlignedBB outline = new AxisAlignedBB(origin, origin.add(size, 0, size));
        WorldOverlay.draw(() -> RenderGlobal.drawSelectionBoundingBox(outline, 1, 0, 0, 0.1f));
    }

    private interface TreeAction {
        boolean run();
    }

    private static final class WaitAction implements TreeAction {
        private int ticks;
        private WaitAction(int ticks) { this.ticks = ticks; }
        @Override public boolean run() { return ticks-- <= 0; }
    }

    private final class PlaceAction implements TreeAction {
        private final BlockPos position;
        private final int slot;

        private PlaceAction(BlockPos position, int slot) {
            this.position = position;
            this.slot = slot;
        }

        @Override public boolean run() {
            BlockPlacement.place(mc, position, slot);
            return true;
        }
    }

    private final class BonemealAction implements TreeAction {
        private final BlockPos position;
        private final int slot;

        private BonemealAction(BlockPos position, int slot) {
            this.position = position;
            this.slot = slot;
        }

        @Override public boolean run() {
            BlockPlacement.use(mc, position, EnumFacing.UP, slot);
            return true;
        }
    }
}
