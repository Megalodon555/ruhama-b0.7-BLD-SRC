package bleach.a32k.module.modules;

import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import bleach.a32k.module.Setting;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class ElytraFly extends Module {
    private final Setting.Mode mode = setting(new Setting.Mode("Mode: ", "Flat", "Boost"));
    private final Setting.Slider max = setting(new Setting.Slider("Boost Max: ", 0.1, 4, 1.35, 2));
    private final Setting.Toggle accelerate = setting(new Setting.Toggle("Accelerate", true));
    private final Setting.Slider glide = setting(new Setting.Slider("Glide: ", 0.00001, 0.0005, 0.0002, 5));
    private final Setting.Slider flatSpeed = setting(new Setting.Slider("Flat Speed: ", 0.01, 3, 1, 2));
    private EntityPlayerSP flatPlayer;
    private float oldFlySpeed;
    private boolean oldFlying;
    private boolean oldAllowFlying;

    public ElytraFly() { super("ElytraFly", Category.MISC, "Elytra booster"); }

    @Override
    protected void onTick() {
        EntityPlayerSP player = mc.player;
        if (flatPlayer != null && flatPlayer != player) releaseFlat();
        if ("Flat".equals(mode.save())) {
            if (player.onGround || !mc.isSingleplayer() && !player.capabilities.allowFlying) {
                releaseFlat();
                return;
            }
            if (player.isElytraFlying() && flatPlayer == null) {
                flatPlayer = player;
                oldFlySpeed = player.capabilities.getFlySpeed();
                oldFlying = player.capabilities.isFlying;
                oldAllowFlying = player.capabilities.allowFlying;
                player.capabilities.setFlySpeed(0.915f);
                player.capabilities.isFlying = true;
                if (mc.isSingleplayer()) player.capabilities.allowFlying = true;
            } else if (flatPlayer == player && player.capabilities.isFlying) {
                player.setVelocity(0, 0, 0);
                player.setPosition(player.posX, player.posY - glide.get(), player.posZ);
                player.capabilities.setFlySpeed((float) flatSpeed.get());
                player.setSprinting(false);
            }
            return;
        }

        releaseFlat();
        if (!player.isElytraFlying()) return;
        BlockPos feet = player.getPosition();
        if (mc.world.getBlockState(feet.add(0, -0.1, 0)).getMaterial() instanceof MaterialLiquid
                && mc.world.getBlockState(feet.up()).getBlock() == Blocks.AIR && player.motionY > 0) {
            player.addVelocity(0, 0.05, 0);
        }
        if (player.motionY <= -0.09) return;
        double speed = speed(player);
        while (speed > max.get()) {
            player.motionX *= 0.95;
            player.motionY *= 0.95;
            player.motionZ *= 0.95;
            speed = speed(player);
        }
        Vec3d boost = new Vec3d(0, 0, 0.23)
                .rotatePitch(-(float) Math.toRadians(player.rotationPitch))
                .rotateYaw(-(float) Math.toRadians(player.rotationYaw));
        if (accelerate.enabled && MathHelper.clamp(speed / 2, 0, Math.max(0, max.get() - 0.25)) < 0.23) {
            boost = boost.scale(0.2);
        }
        player.addVelocity(boost.x, boost.y, boost.z);
    }

    private static double speed(EntityPlayerSP player) {
        return Math.abs(player.motionX) + Math.abs(player.motionY) + Math.abs(player.motionZ);
    }

    @Override protected void onDisable() { releaseFlat(); }

    private void releaseFlat() {
        if (flatPlayer == null) return;
        flatPlayer.capabilities.setFlySpeed(oldFlySpeed);
        flatPlayer.capabilities.isFlying = oldFlying;
        if (mc.isSingleplayer() && flatPlayer == mc.player) flatPlayer.capabilities.allowFlying = oldAllowFlying;
        flatPlayer = null;
    }
}
