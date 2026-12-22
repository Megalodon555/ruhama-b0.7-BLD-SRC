package bleach.a32k.module.modules;

import bleach.a32k.gui.WorldOverlay;
import bleach.a32k.module.Category;
import bleach.a32k.module.Module;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

abstract class CrystalCombat extends Module {
    private BlockPos markedBase;
    private long lastPlace;
    private int lastAttack;

    CrystalCombat(String name, String description) { super(name, Category.COMBAT, description); }

    final void updateCrystalCombat(boolean players, boolean mobs, boolean animals, boolean autoSwitch, boolean place,
                                   boolean alwaysPlace, boolean explode, boolean antiWeakness, boolean rayTrace,
                                   boolean rotate, double placeRange, double hitRange, long delay, int hitDelay,
                                   double damageFactor) {
        markedBase = null;
        if (mc.currentScreen != null || mc.player.isSpectator()) return;
        double reach = mc.playerController.getBlockReachDistance();
        if (explode && mc.player.ticksExisted - lastAttack >= hitDelay) {
            EntityEnderCrystal crystal = nearestCrystal(Math.min(reach, hitRange), rayTrace);
            if (crystal != null) {
                int oldSlot = mc.player.inventory.currentItem;
                try {
                    if (antiWeakness && mc.player.isPotionActive(MobEffects.WEAKNESS)) selectWeapon();
                    if (rotate) face(crystal.getPositionVector().addVector(0, 0.5, 0));
                    mc.playerController.attackEntity(mc.player, crystal);
                    mc.player.swingArm(EnumHand.MAIN_HAND);
                    lastAttack = mc.player.ticksExisted;
                } finally {
                    mc.player.inventory.currentItem = oldSlot;
                }
                if (!alwaysPlace) return;
            }
        }
        if (!place) return;
        boolean offhand = mc.player.getHeldItemOffhand().getItem() == Items.END_CRYSTAL;
        int previous = mc.player.inventory.currentItem;
        int slot = offhand || mc.player.getHeldItemMainhand().getItem() == Items.END_CRYSTAL ? previous
                : autoSwitch ? BlockPlacement.hotbarSlot(mc, Items.END_CRYSTAL, -1) : -1;
        if (slot < 0) return;
        EnumHand hand = offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
        BlockPos base = bestBase(players, mobs, animals, Math.min(placeRange, reach), rayTrace, damageFactor);
        if (base == null) return;
        markedBase = base;
        long now = System.currentTimeMillis();
        if (now - lastPlace < delay) return;
        Vec3d face = new Vec3d(base).addVector(0.5, 1, 0.5);
        try {
            if (rotate) face(face);
            mc.player.inventory.currentItem = slot;
            if (mc.playerController.processRightClickBlock(mc.player, mc.world, base, EnumFacing.UP, face, hand)
                    == EnumActionResult.SUCCESS) {
                mc.player.swingArm(hand);
                lastPlace = now;
            }
        } finally {
            mc.player.inventory.currentItem = previous;
        }
    }

    private EntityEnderCrystal nearestCrystal(double range, boolean rayTrace) {
        EntityEnderCrystal nearest = null;
        double distanceLimit = range * range;
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityEnderCrystal) || entity.isDead || (rayTrace && !mc.player.canEntityBeSeen(entity))) continue;
            double distance = mc.player.getDistanceSq(entity);
            if (distance < distanceLimit) {
                nearest = (EntityEnderCrystal) entity;
                distanceLimit = distance;
            }
        }
        return nearest;
    }

    private BlockPos bestBase(boolean players, boolean mobs, boolean animals, double range, boolean rayTrace,
                              double damageFactor) {
        List<EntityLivingBase> targets = new ArrayList<>();
        for (Entity entity : mc.world.loadedEntityList) {
            if (entity instanceof EntityLivingBase && entity != mc.player && entity.isEntityAlive()
                    && mc.player.getDistanceSq(entity) <= 144
                    && (players && entity instanceof EntityPlayer && !((EntityPlayer) entity).isSpectator()
                    || mobs && entity instanceof IMob || animals && entity instanceof EntityAnimal)) {
                targets.add((EntityLivingBase) entity);
            }
        }
        if (targets.isEmpty()) return null;
        int extent = (int) Math.ceil(range);
        BlockPos feet = mc.player.getPosition();
        Vec3d eyes = mc.player.getPositionEyes(1);
        BlockPos best = null;
        double score = 0;
        for (BlockPos base : BlockPos.getAllInBoxMutable(feet.add(-extent, -extent, -extent), feet.add(extent, extent, extent))) {
            if (!mc.world.isBlockLoaded(base) || !canPlace(base)) continue;
            Vec3d center = new Vec3d(base).addVector(0.5, 1, 0.5);
            if (eyes.squareDistanceTo(center) > range * range) continue;
            if (rayTrace) {
                RayTraceResult hit = mc.world.rayTraceBlocks(eyes, center.addVector(0, -0.01, 0));
                if (hit == null || !base.equals(hit.getBlockPos()) || hit.sideHit != EnumFacing.UP) continue;
            }
            double own = damage(center, mc.player, damageFactor);
            if (own >= mc.player.getHealth() + mc.player.getAbsorptionAmount()) continue;
            for (EntityLivingBase target : targets) {
                double damage = damage(center, target, damageFactor);
                if (damage > score && damage > own) {
                    best = base.toImmutable();
                    score = damage;
                }
            }
        }
        return best;
    }

    private boolean canPlace(BlockPos base) {
        Block block = mc.world.getBlockState(base).getBlock();
        if (block != Blocks.BEDROCK && block != Blocks.OBSIDIAN) return false;
        BlockPos above = base.up();
        return mc.world.isAirBlock(above) && mc.world.isAirBlock(above.up())
                && mc.world.getEntitiesWithinAABBExcludingEntity(null, new AxisAlignedBB(above, above.add(1, 2, 1))).isEmpty();
    }

    private double damage(Vec3d crystal, EntityLivingBase target, double factor) {
        double distance = target.getDistance(crystal.x, crystal.y, crystal.z) / 12;
        if (distance > 1) return 0;
        double impact = (1 - distance) * mc.world.getBlockDensity(crystal, target.getEntityBoundingBox());
        return (int) ((impact * impact + impact) * factor * 6 + 1);
    }

    private void selectWeapon() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.inventory.getStackInSlot(i).getItem() instanceof ItemSword
                    || mc.player.inventory.getStackInSlot(i).getItem() instanceof ItemTool) {
                mc.player.inventory.currentItem = i;
                return;
            }
        }
    }

    private void face(Vec3d position) {
        Vec3d direction = position.subtract(mc.player.getPositionEyes(1));
        mc.player.rotationYaw = (float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90;
        mc.player.rotationPitch = (float) -Math.toDegrees(Math.atan2(direction.y, Math.hypot(direction.x, direction.z)));
    }

    @Override
    protected void onRender(float partialTicks) {
        if (markedBase == null) return;
        WorldOverlay.draw(() -> WorldOverlay.box(new AxisAlignedBB(markedBase), new float[] {1, 1, 1}));
    }

    @Override
    protected void onDisable() {
        markedBase = null;
        lastPlace = 0;
        lastAttack = 0;
    }
}
