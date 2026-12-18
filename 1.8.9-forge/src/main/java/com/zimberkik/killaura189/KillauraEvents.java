package com.zimberkik.killaura189;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;

public class KillauraEvents {

    public static EntityLivingBase currentTarget = null;
    public static float targetYaw = 0.0F;
    public static float targetPitch = 0.0F;

    private int attackCooldown = 0;
    private int spinTicks = 0;
    private int hitsInSpin = 0;
    private float spinDirection = 1.0F;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        Minecraft mc = Minecraft.getMinecraft();
        if (!KillauraMod.isEnabled || mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            reset();
            return;
        }

        if (currentTarget == null || !currentTarget.isEntityAlive() || mc.thePlayer.getDistanceToEntity(currentTarget) > 5.0D) {
            currentTarget = findTarget(mc);
        }

        if (currentTarget == null) {
            reset();
            return;
        }

        double dist = mc.thePlayer.getDistanceToEntity(currentTarget);

        mc.thePlayer.movementInput.moveForward = 0;
        mc.thePlayer.movementInput.moveStrafe = 0;
        mc.thePlayer.movementInput.jump = false;
        mc.thePlayer.movementInput.sneak = false;

        double diffX = currentTarget.posX - mc.thePlayer.posX;
        double diffY = (currentTarget.posY + (currentTarget.height / 2.0)) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double diffZ = currentTarget.posZ - mc.thePlayer.posZ;
        double distSqrt = MathHelper.sqrt_double(diffX * diffX + diffZ * diffZ);
        
        targetYaw = (float) (Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        targetPitch = (float) -(Math.atan2(diffY, distSqrt) * 180.0D / Math.PI);

        // === ИЗМЕНЕННЫЙ КОНТРОЛЬ ДИСТАНЦИИ (3.5 блока) ===
        double speed = 0.0D;
        if (dist > 3.6D) {
            speed = 0.25D; // Подбегаем плавно
        } else if (dist < 3.4D) {
            speed = -0.45D; // ОТХОДИМ РЕЗКО (чтобы не задевать хитбоксы)
        }

        if (speed != 0.0D) {
            mc.thePlayer.motionX = (diffX / distSqrt) * speed;
            mc.thePlayer.motionZ = (diffZ / distSqrt) * speed;
        } else {
            mc.thePlayer.motionX = 0.0D;
            mc.thePlayer.motionZ = 0.0D;
        }

        if (spinTicks > 0) {
            spinTicks--;
            
            // === УСКОРЕННЫЙ СПИН ===
            // 45 градусов за тик (8 тиков * 45 = 360 градусов)
            mc.thePlayer.rotationYaw += 45.0F * spinDirection;
            
            if (spinTicks == 0) {
                performAttack(mc, currentTarget);
                attackCooldown = 5; 
            }
            return; 
        }

        mc.thePlayer.rotationYaw = targetYaw;
        mc.thePlayer.rotationPitch = targetPitch;

        if (attackCooldown > 0) {
            attackCooldown--;
        } else {
            if (hitsInSpin < 3) {
                spinTicks = 8; // Спин теперь длится 8 тиков (быстрее)
                spinDirection = (hitsInSpin % 2 == 0) ? 1.0F : -1.0F; 
                hitsInSpin++;
            } else {
                performAttack(mc, currentTarget);
                hitsInSpin = 0;
                attackCooldown = 10;
            }
        }
    }

    private void performAttack(Minecraft mc, EntityLivingBase target) {
        mc.thePlayer.rotationYaw = targetYaw;
        mc.thePlayer.rotationPitch = targetPitch;
        mc.playerController.attackEntity(mc.thePlayer, target);
        mc.thePlayer.swingItem();
    }

    private EntityLivingBase findTarget(Minecraft mc) {
        List<Entity> entities = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().expand(5.0D, 5.0D, 5.0D));
        EntityLivingBase closest = null;
        double closestDist = 999.0D;

        for (Entity e : entities) {
            if (!(e instanceof EntityLivingBase) || !e.isEntityAlive()) continue;
            EntityLivingBase living = (EntityLivingBase) e;
            if (living instanceof EntityAnimal) continue; 
            
            if (living instanceof IMob || living instanceof EntityPlayer) {
                double d = mc.thePlayer.getDistanceToEntity(living);
                if (d < closestDist) {
                    closestDist = d;
                    closest = living;
                }
            }
        }
        return closest;
    }

    private void reset() {
        attackCooldown = 0;
        spinTicks = 0;
        hitsInSpin = 0;
        currentTarget = null;
    }
}