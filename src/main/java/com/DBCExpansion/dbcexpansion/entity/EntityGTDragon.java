package com.DBCExpansion.dbcexpansion.entity;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.gui.GuiHandler;
import com.DBCExpansion.dbcexpansion.util.DetectionUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

public class EntityGTDragon extends EntityCreature {
    private static final String GRANTED_KEY = "Granted";
    private static final String GUI_OPEN_KEY = "GuiOpen";
    private boolean granted;
    private boolean guiOpen;
    public int randomSoundDelay = 0;
    private int time = 0;
    public int timeBack = 0;
    protected Entity closestEntity;
    private final float maxDistanceForPlayer;
    private int lookTime;
    private Class watchedClass;
    float var1;
    private int jumpTicks;

    public EntityGTDragon(World par1World) {
        super(par1World);
        this.granted = false;
        this.var1 = 8.0F;
        this.maxDistanceForPlayer = 4.0F;
        this.jumpTicks = 0;
        this.experienceValue = 0;
        setAlwaysRenderNameTag(false);
        setSize(2.0F, 25.0F);
        this.width = 5.0F;
        this.height = 25.0F;
        this.boundingBox.maxX = this.boundingBox.minX + this.width;
        this.boundingBox.maxZ = this.boundingBox.minZ + this.width;
        this.boundingBox.maxY = this.boundingBox.minY + this.height;
        this.tasks.addTask(0, new EntityAIWatchClosest2(this, EntityPlayer.class, 3.0F, 1.0F));
        this.tasks.addTask(1, new EntityAIWatchClosest2(this, EntityPlayer.class, 3.0F, 1.0F));
    }

    // 添加 NBT 持久化方法
    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean(GRANTED_KEY, this.granted);
        nbt.setBoolean(GUI_OPEN_KEY, this.guiOpen);
        nbt.setInteger("TimeBack", this.timeBack);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.granted = nbt.getBoolean(GRANTED_KEY);
        this.guiOpen = nbt.getBoolean(GUI_OPEN_KEY);
        this.timeBack = nbt.getInteger("TimeBack");

        // 如果已经许愿过，重新加载时自动消失
        if (this.granted && !this.worldObj.isRemote) {
            this.setDead();
            return;
        }
    }

    public boolean interact(EntityPlayer par1EntityPlayer) {
        // 检查是否已经许愿过
        if (this.granted) {
            return false;
        }

        ItemStack var2 = par1EntityPlayer.inventory.getCurrentItem();
        boolean var3 = (var2 != null);
        if (isEntityAlive()) {
            // 首先标记为已许愿
            this.granted = true;
            this.guiOpen = true; // 标记GUI已打开

            if (!this.worldObj.isRemote) {
                // 服务器端：设置许愿次数
                NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                nbt.setInteger("GTWish", 1);

                // 生成新的神龙实体
                EntityGTDragon2 Dragon2 = new EntityGTDragon2(par1EntityPlayer.worldObj);
                Dragon2.setLocationAndAngles((int)this.posX, (int)this.posY+1, (int)this.posZ, this.rotationYaw, 0.0F);
                Dragon2.timeBack = this.timeBack;
                this.worldObj.spawnEntityInWorld((Entity)Dragon2);

                // 设置死亡
                this.setDead();
            } else {
                // 客户端：设置许愿次数并打开GUI
                NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                nbt.setInteger("GTWish", 1);
                par1EntityPlayer.openGui(DBCExpansion.instance, GuiHandler.GUI_BLACK_STAR_SHENRON, par1EntityPlayer.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ);
            }
            return true;
        }
        return super.interact(par1EntityPlayer);
    }

    protected void updateAITasks() {}

    public void shouldExecute() { // 建议重命名为 updateLookAtNearestPlayer 或 performLookingLogic
        this.closestEntity = (Entity)this.worldObj.getClosestPlayerToEntity((Entity)this, this.maxDistanceForPlayer);
        if (this.closestEntity != null) {
            this.watchedClass = EntityPlayer.class;
            this.getLookHelper().setLookPosition(this.closestEntity.posX, this.closestEntity.posY + 2.0D, this.closestEntity.posZ, 10.0F, getVerticalFaceSpeed());
        }
    }

    public void onUpdate() {
        // 如果已经许愿过，立即返回
        if (this.granted) {
            if (!this.worldObj.isRemote) {
                // 检查是否有玩家正在与神龙交互（即GUI是否打开）
                // 如果没有玩家在交互，或者许愿次数已用完，就消失
                if (!hasPlayerWithGuiOpen()) {
                    this.setDead();
                    return;
                }
            }
            return;
        }

        if (this.randomSoundDelay <= 0 || --this.randomSoundDelay == 0);
        this.time++;
        if (this.time == 1 && this.worldObj.isRemote) {
            DetectionUtils.detectPlayersAndSetGlobalFlag((Entity) this);
        }

        // 只在服务器端检查玩家存在
        if (!this.worldObj.isRemote) {
            float r = 30.0F;
            AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(this.posX - r, this.posY - r, this.posZ - r, this.posX + r, this.posY + r, this.posZ + r);
            List list = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, aabb);
            if (list.size() == 0) {
                this.setDead();
                return;
            }
        }

        super.onUpdate();
        shouldExecute();
    }

    // 检查是否有玩家正在与神龙交互
    private boolean hasPlayerWithGuiOpen() {
        float r = 30.0F;
        AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(this.posX - r, this.posY - r, this.posZ - r, this.posX + r, this.posY + r, this.posZ + r);
        List<EntityPlayer> players = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, aabb);

        for (EntityPlayer player : players) {
            NBTTagCompound nbt = player.getEntityData();
            if (nbt.hasKey("GTWish")) {
                int wishes = nbt.getInteger("GTWish");
                if (wishes > 0) {
                    // 玩家还有许愿次数，神龙继续存在
                    return true;
                }
            }
        }

        // 没有玩家有许愿次数了，神龙可以消失了
        return false;
    }

    // 服务器端方法：关闭GUI时调用
    public void onGuiClosed() {
        this.guiOpen = false;
    }

    @SideOnly(Side.CLIENT)
    public String getTexture() {
        return "dbcexpansion:textures/entity/GTDragon.png";
    }

    public boolean getCanSpawnHere() {
        return (this.worldObj.checkNoEntityCollision(this.boundingBox) && this.worldObj.getCollidingBoundingBoxes((Entity)this, this.boundingBox).isEmpty() && !this.worldObj.isAnyLiquid(this.boundingBox));
    }

    public void onLivingUpdate() {
        // 如果已经许愿过，跳过更新逻辑
        if (this.granted) {
            return;
        }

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
        EntityPlayer var2 = this.worldObj.getClosestPlayerToEntity((Entity)this, this.var1);
        if (var2 != null) {
            this.closestEntity = (Entity)var2;
            this.numTicksToChaseTarget = 10 + this.rand.nextInt(20);
        } else {
            this.randomYawVelocity = (this.rand.nextFloat() - 0.5F) * 20.0F;
        }
        if (this.closestEntity != null) {
            faceEntity(this.closestEntity, 10.0F, getVerticalFaceSpeed());
            if (this.numTicksToChaseTarget-- <= 0 || this.closestEntity.isDead || this.closestEntity.getDistanceSqToEntity((Entity)this) > (this.var1 * this.var1))
                this.closestEntity = null;
        }
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10000.0D);
    }
}
