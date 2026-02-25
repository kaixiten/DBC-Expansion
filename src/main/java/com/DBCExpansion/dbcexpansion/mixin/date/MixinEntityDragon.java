package com.DBCExpansion.dbcexpansion.mixin.date;

import JinRyuu.DragonBC.common.Npcs.EntityDragon;
import JinRyuu.DragonBC.common.Npcs.EntityDragon2;
import JinRyuu.DragonBC.common.mod_DragonBC;
import JinRyuu.JRMCore.JRMCoreH;
import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.config.Config;
import com.DBCExpansion.dbcexpansion.gui.GuiHandler;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityDragon.class)
public class MixinEntityDragon extends EntityCreature {

    @Shadow
    private boolean granted;

    public MixinEntityDragon(World world) {
        super(world);
    }

    @Overwrite
    public boolean interact(EntityPlayer par1EntityPlayer) {
        EntityDragon dragon = (EntityDragon) (Object) this;
        ItemStack var2 = par1EntityPlayer.inventory.getCurrentItem();
        boolean var3 = (var2 != null);

        if (!dragon.worldObj.isRemote) {
            if (!this.granted) {
                this.granted = true;
                try {
                    // 设置玩家的NBT数据
                    NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                    nbt.setInteger("DQWish", 1);

                    // 设置许愿计数
                    JRMCoreH.setInt(1, par1EntityPlayer, "jrmcWishes");
                    JRMCoreH.setInt(0, par1EntityPlayer, "jrmcDrgn");

                    // 创建新的神龙实体
                    EntityDragon2 Dragon2 = new EntityDragon2(par1EntityPlayer.worldObj);
                    if (Dragon2 == null) {
                        this.granted = false; // 回滚状态
                        return false; // 生成失败，返回
                    }

                    // 设置新实体的位置和朝向
                    Dragon2.setLocationAndAngles(
                        dragon.posX,
                        dragon.posY,
                        dragon.posZ,
                        dragon.rotationYaw, 0.0F);
                    Dragon2.timeBack = dragon.timeBack;

                    // 初始化新实体
                    Dragon2.onSpawnWithEgg(null);

                    // 验证新实体是否有效（例如，检查其位置是否合理）
                    if (Dragon2.posX == 0 && Dragon2.posY == 0 && Dragon2.posZ == 0) {
                        this.granted = false; // 回滚状态
                        return false;
                    }

                    // 在服务器上生成新实体
                    // spawnEntityInWorld 返回 boolean，true 表示成功
                    boolean spawnSuccess = par1EntityPlayer.worldObj.spawnEntityInWorld(Dragon2);
                    if (!spawnSuccess) {
                         this.granted = false; // 回滚状态
                         return false;
                     }

                     // 额外验证：检查实体是否真的被添加到了世界的加载列表中
                     if (!par1EntityPlayer.worldObj.loadedEntityList.contains(Dragon2)) {
                         par1EntityPlayer.worldObj.loadedEntityList.add(Dragon2);
                         if (!par1EntityPlayer.worldObj.loadedEntityList.contains(Dragon2)) {
                             this.granted = false; // 回滚状态
                             return false;
                         }
                     }
                    dragon.setDead();
                    if (Config.enableNEWGUI) {
                        par1EntityPlayer.openGui(DBCExpansion.instance, GuiHandler.GUI_SHENRON,
                            par1EntityPlayer.worldObj,
                            (int)Dragon2.posX,
                            (int)Dragon2.posY,
                            (int)Dragon2.posZ);
                    } else {
                        par1EntityPlayer.openGui(mod_DragonBC.instance, 2, par1EntityPlayer.worldObj,
                            (int)Dragon2.posX, (int)Dragon2.posY, (int)Dragon2.posZ);
                    }
                    return true;

                } catch (Exception e) {
                    this.granted = false;
                    return false;
                }
            } else {
                return true; // 返回true以阻止原始交互，但不做任何事情
            }
        }
        // 客户端处理
        else {
             // 客户端仅处理GUI，不涉及实体逻辑
            if (Config.enableNEWGUI) {
                NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                nbt.setInteger("DQWish", 1);
                par1EntityPlayer.openGui(DBCExpansion.instance, GuiHandler.GUI_SHENRON,
                    par1EntityPlayer.worldObj,
                    (int)dragon.posX,
                    (int)dragon.posY,
                    (int)dragon.posZ);
            } else {
                if (!this.granted) { // 客户端也检查granted，提供视觉反馈
                    par1EntityPlayer.openGui(mod_DragonBC.instance, 2, par1EntityPlayer.worldObj,
                        (int)dragon.posX, (int)dragon.posY, (int)dragon.posZ);
                }
            }
            return true;
        }
    }
}
