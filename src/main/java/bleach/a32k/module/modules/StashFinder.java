package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.ClientCommandHandler;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StashFinder extends Module {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    private final Setting.Mode mode = setting(new Setting.Mode("Mode: ", "Current", "0, 0"));
    private final Setting.Slider gap = setting(new Setting.Slider("Fly Gap: ", 0, 10, 4, 0));
    private final Setting.Toggle debug = setting(new Setting.Toggle("Debug", false));
    private final Setting.Toggle shulkers = setting(new Setting.Toggle("Shulker Log", true));
    private final Setting.Toggle chests = setting(new Setting.Toggle("Chest Log", true));
    private final Setting.Toggle signs = setting(new Setting.Toggle("Sign Log", true));
    private final Setting.Slider minChest = setting(new Setting.Slider("Min Chest: ", 0, 50, 20, 0));
    private final Setting.Toggle active = setting(new Setting.Toggle("Active", true));
    private final Path logFile;
    private final Logger logger;
    private final Set<BlockPos> recordedBlocks = new HashSet<>();
    private final Set<ChunkPos> recordedChunks = new HashSet<>();
    private WorldClient world;
    private ChunkPos requestedOrigin;
    private ChunkPos origin;
    private int ringSize;
    private int destination;

    public StashFinder(Path directory, Logger logger) {
        super("StashFinder", Category.MISC, "Explores Chunks around you using the elytra and logs stashes");
        logFile = directory.resolve("ruhama").resolve("stashfinder.txt");
        this.logger = logger;
    }

    public void registerCommand() {
        ClientCommandHandler.instance.registerCommand(new CommandBase() {
            @Override public String getName() { return "stashfinder"; }
            @Override public String getUsage(ICommandSender sender) { return "/stashfinder <x> <z>"; }
            @Override public int getRequiredPermissionLevel() { return 0; }

            @Override
            public void execute(MinecraftServer server, ICommandSender sender, String[] arguments) throws CommandException {
                if (arguments.length != 2) throw new WrongUsageException(getUsage(sender));
                int x = parseInt(arguments[0], -30000000, 30000000);
                int z = parseInt(arguments[1], -30000000, 30000000);
                requestedOrigin = new ChunkPos(new BlockPos(x, 0, z));
                origin = null;
                sender.sendMessage(new TextComponentString("StashFinder: Starting from " + x + ", " + z));
            }
        });
    }

    @Override
    protected void onTick() {
        if (world != mc.world) {
            world = mc.world;
            origin = null;
            recordedBlocks.clear();
            recordedChunks.clear();
        }
        if (!active.enabled) return;
        if (mc.player.ticksExisted % 20 == 0) scan();
        if (mc.player.isElytraFlying() && mc.currentScreen == null && !mc.gameSettings.keyBindSneak.isKeyDown()) steer();
    }

    private void scan() {
        Map<ChunkPos, Integer> counts = new HashMap<>();
        List<String> entries = new ArrayList<>();
        for (TileEntity tile : mc.world.loadedTileEntityList) {
            BlockPos pos = tile.getPos();
            if (chests.enabled && tile instanceof TileEntityChest) {
                counts.merge(new ChunkPos(pos), 1, Integer::sum);
            } else if (shulkers.enabled && tile instanceof TileEntityShulkerBox && !recordedBlocks.contains(pos)) {
                entries.add("Shulker: " + coordinates(pos) + " | " + now());
                recordedBlocks.add(pos);
            } else if (signs.enabled && tile instanceof TileEntitySign && !recordedBlocks.contains(pos)) {
                List<String> lines = new ArrayList<>();
                for (ITextComponent line : ((TileEntitySign) tile).signText) lines.add(line.getUnformattedText().replace('\n', ' '));
                entries.add("Sign <" + String.join(" | ", lines) + "> | " + coordinates(pos) + " | " + now());
                recordedBlocks.add(pos);
            }
        }
        for (Map.Entry<ChunkPos, Integer> chunk : counts.entrySet()) {
            if (chunk.getValue() < minChest.get() || !recordedChunks.add(chunk.getKey())) continue;
            entries.add(chunk.getValue() + "x Chest | " + chunk.getKey().getXStart() + ", "
                    + chunk.getKey().getZStart() + " | " + now());
        }
        if (entries.isEmpty()) return;
        try {
            Files.createDirectories(logFile.getParent());
            Files.write(logFile, entries, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (debug.enabled) {
                for (String line : entries) mc.player.sendMessage(new TextComponentString(line));
            }
        } catch (IOException error) {
            logger.warn("Could not write the stash log", error);
            active.enabled = false;
        }
    }

    private void steer() {
        if (origin == null) {
            origin = requestedOrigin != null ? requestedOrigin
                    : "0, 0".equals(mode.save()) ? new ChunkPos(0, 0) : new ChunkPos(mc.player.getPosition());
            ChunkPos current = new ChunkPos(mc.player.getPosition());
            ringSize = Math.max(1, Math.max(Math.abs(current.x - origin.x), Math.abs(current.z - origin.z)));
            destination = 0;
        }
        int step = Math.max(1, (int) gap.get());
        int sideLength = 2 * ringSize;
        int offset = Math.min(destination % (sideLength + 1), sideLength) - ringSize;
        int side = destination / (sideLength + 1);
        int dx = side == 0 ? offset : side == 1 ? ringSize : side == 2 ? -offset : -ringSize;
        int dz = side == 0 ? -ringSize : side == 1 ? offset : side == 2 ? ringSize : -offset;
        double x = (origin.x + dx) * 16.0 + 8 - mc.player.posX;
        double z = (origin.z + dz) * 16.0 + 8 - mc.player.posZ;
        if (Math.hypot(x, z) < 12) {
            destination++;
            if (destination >= 4 * (sideLength + 1)) {
                ringSize += step;
                destination = 0;
            }
        } else {
            float yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90;
            mc.player.rotationYaw += MathHelper.wrapDegrees(yaw - mc.player.rotationYaw);
        }
    }

    @Override protected void onDisable() { origin = null; }

    private static String now() { return DATE.format(LocalDateTime.now()); }

    private static String coordinates(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }
}
