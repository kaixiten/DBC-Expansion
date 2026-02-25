package com.DBCExpansion.dbcexpansion.entity;

import JinRyuu.DragonBC.common.DBCH;
import JinRyuu.DragonBC.common.mod_DragonBC;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDaimaPorunga2 extends EntityCreature {
    public int randomSoundDelay = 0;

    public int timeBack;

    protected Entity closestEntity;

    float var1;

    private int age;

    private int jumpTicks;

    public EntityDaimaPorunga2(World par1World) {
        super(par1World);
        this.var1 = 8.0F;
        this.jumpTicks = 0;
        this.experienceValue = 0;
        this.width = 5.0F;
        this.height = 32.0F;
        this.tasks.addTask(0, (EntityAIBase)new EntityAIWatchClosest2((EntityLiving)this, EntityPlayer.class, 3.0F, 1.0F));
        this.tasks.addTask(1, (EntityAIBase)new EntityAIWatchClosest2((EntityLiving)this, EntityPlayer.class, 3.0F, 1.0F));
    }

    public boolean interact(EntityPlayer par1EntityPlayer) {
        ItemStack var2 = par1EntityPlayer.inventory.getCurrentItem();
        boolean var3 = (var2 != null);
        if (isEntityAlive())
            return true;
        return super.interact(par1EntityPlayer);
    }

    protected void updateAITasks() {}

    public void onUpdate() {
        if (this.randomSoundDelay <= 0 || --this.randomSoundDelay == 0);
        this.motionX *= 0.0D;
        this.motionZ *= 0.0D;
        super.onUpdate();
        this.age++;
        if (this.age == 200) {
            setDead();
        }
        if (this.worldObj.isRemote)
            DBCH.dragonSum((Entity)this);
    }

    @SideOnly(Side.CLIENT)
    public String getTexture() {
        return "dbcexpansion:textures/entity/daimaporunga.png";
    }

    public boolean getCanSpawnHere() {
        return (this.worldObj.checkNoEntityCollision(this.boundingBox) && this.worldObj.getCollidingBoundingBoxes((Entity)this, this.boundingBox).isEmpty() && !this.worldObj.isAnyLiquid(this.boundingBox));
    }

    public void onLivingUpdate() {
        if (this.jumpTicks > 0)
            this.jumpTicks--;
        if (this.newPosRotationIncrements > 0) {
            double d0 = this.posX + (this.newPosX - this.posX) / this.newPosRotationIncrements;
            double d1 = this.posY + (this.newPosY - this.posY) / this.newPosRotationIncrements;
            double d2 = this.posZ + (this.newPosZ - this.posZ) / this.newPosRotationIncrements;
            double d3 = MathHelper.wrapAngleTo180_double(this.newRotationYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + d3 / this.newPosRotationIncrements);
            this.rotationPitch = (float)(this.rotationPitch + (this.newRotationPitch - this.rotationPitch) / this.newPosRotationIncrements);
            this.newPosRotationIncrements--;
            setPosition(d0, d1, d2);
            setRotation(this.rotationYaw, this.rotationPitch);
        } else if (!this.worldObj.isRemote) {
            this.motionX *= 0.98D;
            this.motionY *= 0.98D;
            this.motionZ *= 0.98D;
        }
        if (Math.abs(this.motionX) < 0.005D)
            this.motionX = 0.0D;
        if (Math.abs(this.motionY) < 0.005D)
            this.motionY = 0.0D;
        if (Math.abs(this.motionZ) < 0.005D)
            this.motionZ = 0.0D;
        this.worldObj.theProfiler.startSection("ai");
        if (isMovementBlocked()) {
            this.isJumping = false;
            this.moveStrafing = 0.0F;
            this.moveForward = 0.0F;
            this.randomYawVelocity = 0.0F;
        } else if (!this.worldObj.isRemote) {
            if (isAIEnabled()) {
                this.worldObj.theProfiler.startSection("newAi");
                updateAITasks();
                this.worldObj.theProfiler.endSection();
            } else {
                this.worldObj.theProfiler.startSection("oldAi");
                this.worldObj.theProfiler.endSection();
                this.rotationYawHead = this.rotationYaw;
            }
        }
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("jump");
        if (this.isJumping) {
            if (!isInWater() && !handleLavaMovement()) {
                if (this.onGround && this.jumpTicks == 0) {
                    jump();
                    this.jumpTicks = 10;
                }
            } else {
                this.motionY += 0.03999999910593033D;
            }
        } else {
            this.jumpTicks = 0;
        }
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("travel");
        this.moveStrafing *= 0.98F;
        this.moveForward *= 0.98F;
        this.randomYawVelocity *= 0.9F;
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("push");
        if (!this.worldObj.isRemote)
            collideWithNearbyEntities();
        this.worldObj.theProfiler.endSection();
        this.worldObj.theProfiler.startSection("looting");
        if (this.worldObj.isRemote || !canPickUpLoot() || this.dead || this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
        this.worldObj.theProfiler.endSection();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.0E-6D);
        this.motionX *= 1.0E-4D;
        this.motionZ *= 1.0E-4D;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(50000.0D);
    }
}
