package com.DBCExpansion.dbcexpansion.mixin.date;

import JinRyuu.DragonBC.common.Npcs.EntityPorunga;
import JinRyuu.DragonBC.common.Npcs.EntityPorunga2;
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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityPorunga.class)
public class MixinEntityPorunga extends EntityCreature {

    @Shadow
    private boolean granted;

    public MixinEntityPorunga(World world) {
        super(world);
    }

    @Overwrite
    public boolean interact(EntityPlayer par1EntityPlayer) {
        EntityPorunga porunga = (EntityPorunga) (Object) this;
        ItemStack var2 = par1EntityPlayer.inventory.getCurrentItem();
        boolean var3 = (var2 != null);

        if (!porunga.worldObj.isRemote) {
            // 检查许愿标志，防止重复触发
            if (!this.granted) {
                this.granted = true;
                try {
                    // 设置玩家的NBT数据
                    NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                    nbt.setInteger("NMKWish", 3);

                    // 设置许愿计数
                    JRMCoreH.setInt(3, par1EntityPlayer, "jrmcWishes");
                    JRMCoreH.setInt(1, par1EntityPlayer, "jrmcDrgn");

                    // 创建新的波伦加实体
                    EntityPorunga2 Porunga2 = new EntityPorunga2(par1EntityPlayer.worldObj);
                    if (Porunga2 == null) {
                        this.granted = false; // 回滚状态
                        return false; // 生成失败，返回
                    }

                    // 设置新实体的位置和朝向
                    Porunga2.setLocationAndAngles(
                        porunga.posX,
                        porunga.posY,
                        porunga.posZ,
                        porunga.rotationYaw, 0.0F);
                    Porunga2.timeBack = porunga.timeBack;

                    // 初始化新实体
                    Porunga2.onSpawnWithEgg(null);

                    // 验证新实体是否有效
                    if (Porunga2.posX == 0 && Porunga2.posY == 0 && Porunga2.posZ == 0) {
                        this.granted = false; // 回滚状态
                        return false;
                    }

                    // 在服务器上生成新实体
                    boolean spawnSuccess = par1EntityPlayer.worldObj.spawnEntityInWorld(Porunga2);
                    if (!spawnSuccess) {
                         this.granted = false; // 回滚状态
                         return false;
                     }

                     if (!par1EntityPlayer.worldObj.loadedEntityList.contains(Porunga2)) {
                         par1EntityPlayer.worldObj.loadedEntityList.add(Porunga2);
                         if (!par1EntityPlayer.worldObj.loadedEntityList.contains(Porunga2)) {
                             this.granted = false; // 回滚状态
                             return false;
                         }
                     }
                    // 删除旧实体
                    porunga.setDead();

                    // 打开GUI
                    if (Config.enableNEWGUI) {
                        par1EntityPlayer.openGui(DBCExpansion.instance, GuiHandler.GUI_PORUNGA,
                            par1EntityPlayer.worldObj,
                            (int)Porunga2.posX,
                            (int)Porunga2.posY,
                            (int)Porunga2.posZ);
                    } else {
                        par1EntityPlayer.openGui(mod_DragonBC.instance, 3, par1EntityPlayer.worldObj,
                            (int)Porunga2.posX, (int)Porunga2.posY, (int)Porunga2.posZ);
                    }
                    return true;

                } catch (Exception e) {
                    this.granted = false;
                    return false;
                }
            } else {
                return true;
            }
        }
        // 客户端处理
        else {
            if (Config.enableNEWGUI) {
                NBTTagCompound nbt = par1EntityPlayer.getEntityData();
                nbt.setInteger("NMKWish", 3);
                par1EntityPlayer.openGui(DBCExpansion.instance, GuiHandler.GUI_PORUNGA,
                    par1EntityPlayer.worldObj,
                    (int)porunga.posX,
                    (int)porunga.posY,
                    (int)porunga.posZ);
            } else {
                if (!this.granted) {
                    par1EntityPlayer.openGui(mod_DragonBC.instance, 3, par1EntityPlayer.worldObj,
                        (int)porunga.posX, (int)porunga.posY, (int)porunga.posZ);
                }
            }
            return true;
        }
    }
}
