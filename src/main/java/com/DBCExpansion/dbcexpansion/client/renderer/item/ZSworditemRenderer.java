package com.DBCExpansion.dbcexpansion.client.renderer.item;

import com.DBCExpansion.dbcexpansion.client.model.item.ZSworditemModel;
import com.DBCExpansion.dbcexpansion.client.model.item.sanitemModel;
import com.DBCExpansion.dbcexpansion.item.ZSworditem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public class ZSworditemRenderer extends GeoItemRenderer<ZSworditem> implements IItemRenderer {

    public ZSworditemRenderer() {
        super(new ZSworditemModel());
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true; // 所有类型都渲染
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true; // 允许辅助渲染
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        float scale = 3.0F;
        GL11.glScalef(scale, scale, scale);
        switch (type) {
            case EQUIPPED: { // 第三人称持剑
                EntityLivingBase entity = (EntityLivingBase) data[1];

                boolean isBlocking = false;
                if (entity instanceof EntityPlayer player) {
                    if (player.isUsingItem()) {
                        ItemStack using = player.getItemInUse();
                        if (using != null && using.getItem() == item.getItem()
                            && using.getItemUseAction() == EnumAction.block) {
                            isBlocking = true;
                        }
                    }
                }

                if (isBlocking) {
                    //第三人称格挡状态
                    GL11.glRotatef(45.0F, 0F, 1F, 0F);
                    GL11.glRotatef(90.0F, 0F, 1F, 0F);
                    GL11.glRotatef(-65.0F, 0F, 0F, 1F);
                    GL11.glRotatef(-90.0F, 1F, 0F, 0F);
                    GL11.glRotatef(35.0F, 0F, 0F, 1F);
                    GL11.glRotatef(40.0F, 1F, 0F, 0F);
                    GL11.glRotatef(45.0F, 0F, 1F, 0F);
                    GL11.glTranslatef(-0.9F, -1.05F, -0.5F);
                    GL11.glTranslatef(0.5F, 0.3F, -0.5F);
                } else {
                    //第三人称持剑
                    GL11.glRotatef(45.0F, 0F, 1F, 0F);
                    GL11.glRotatef(90.0F, 0F, 1F, 0F);
                    GL11.glRotatef(-65.0F, 0F, 0F, 1F);
                    GL11.glTranslatef(-0.9F, -0.6F, -0.5F);
                }
                break;
            }

            case EQUIPPED_FIRST_PERSON: { // 第一人称
                EntityLivingBase entity = (EntityLivingBase) data[1];

                boolean isBlocking = false;
                if (entity instanceof EntityPlayer player) {
                    if (player.isUsingItem()) {
                        ItemStack using = player.getItemInUse();
                        if (using != null && using.getItem() == item.getItem()
                            && using.getItemUseAction() == EnumAction.block) {
                            isBlocking = true;
                        }
                    }
                }

                if (isBlocking) {
                    // 第一人称格挡
                    GL11.glRotatef(45.0F, 0F, 1F, 0F);
                    GL11.glRotatef(25.0F, 0F, 0F, 1F);
                    GL11.glTranslatef(-0.5F, -0.9F, 0.2F);
                } else {
                    // 第一人称持剑
                    GL11.glRotatef(45.0F, 0F, 1F, 0F);
                    GL11.glTranslatef(0.0F, -0.9F, 0.2F);
                }
                break;
            }

            case ENTITY: { // 掉落物
                GL11.glRotatef(90.0F, 0F, 1F, 0F);
                GL11.glRotatef(-45.0F, 0F, 0F, 1F);
                GL11.glTranslatef(-0.13F, -0.2F, -0.12F);
                GL11.glScalef(0.23F, 0.23F, 0.23F);
                break;
            }

            case INVENTORY: { // 物品栏展示
                GL11.glRotatef(-35.0F, 0F, 1F, 0F);
                GL11.glRotatef(-45.0F, 1F, 0F, 0F);
                GL11.glRotatef(5.0F, 0F, 0F, 1F);
                GL11.glTranslatef(-0.12F, 0.0F, 0.0F);
                GL11.glScalef(0.36F, 0.36F, 0.36F);
                break;
            }

            default:
                break;
        }
        super.renderItem(type, item, data);
        GL11.glPopMatrix();
    }
}
