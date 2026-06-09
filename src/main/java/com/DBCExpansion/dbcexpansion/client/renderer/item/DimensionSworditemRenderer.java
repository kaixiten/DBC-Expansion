package com.DBCExpansion.dbcexpansion.client.renderer.item;

import com.DBCExpansion.dbcexpansion.client.model.item.DimensionSworditemModel;
import com.DBCExpansion.dbcexpansion.item.DimensionSwordItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public class DimensionSworditemRenderer extends GeoItemRenderer<DimensionSwordItem> implements IItemRenderer {

    public DimensionSworditemRenderer() {
        super(new DimensionSworditemModel());
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    public int getUniqueID(ItemStack stack) {
        if (stack == null) return 0;
        if (stack.hasTagCompound()) return stack.getTagCompound().toString().hashCode();
        return stack.getItem().getUnlocalizedName().hashCode() ^ stack.getItemDamage();
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        boolean isOnPedestal = false;
        EntityLivingBase renderEntity = null;
        float scale = 3.0F;
        GL11.glScalef(scale, scale, scale);

        if (type == ItemRenderType.EQUIPPED && data.length > 1 && data[1] instanceof EntityLivingBase) {
            renderEntity = (EntityLivingBase) data[1];
            if (renderEntity instanceof EntityPlayer player) {
                ItemStack held = player.getHeldItem();
                if (held != null && ItemStack.areItemStacksEqual(held, item)) {
                } else {
                    isOnPedestal = true;
                }
            } else {
                isOnPedestal = true;
            }
        }

        ItemStack animItem = item;

        if (type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY || isOnPedestal) {
            animItem = new ItemStack(item.getItem(), item.stackSize, item.getItemDamage());
            NBTTagCompound tag = new NBTTagCompound();
            if (item.hasTagCompound()) tag = (NBTTagCompound) item.getTagCompound().copy();
            tag.setBoolean("active", false);
            tag.setBoolean("displayForced", true);
            animItem.setTagCompound(tag);
        }

        switch (type) {
            case EQUIPPED: {
                boolean isBlocking = false;
                if (!isOnPedestal && renderEntity instanceof EntityPlayer player) {
                    if (player.isUsingItem()) {
                        ItemStack using = player.getItemInUse();
                        if (using != null && using.getItem() == item.getItem() && using.getItemUseAction() == EnumAction.block) {
                            isBlocking = true;
                        }
                    }
                }
                if (isOnPedestal) {
                    GL11.glRotatef(50.0F, 0F, 1F, 0F);
                    GL11.glRotatef(20.0F, 0F, 0F, 1F);
                    GL11.glTranslatef(-0.195F, 0.1F, 0.03F);
                    GL11.glScalef(0.4F, 0.4F, 0.4F);
                } else if (isBlocking) {
                    // ====== 第三人称格挡 ======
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
                    // ====== 第三人称正常持剑 ======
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
                        if (using != null && using.getItem() == item.getItem() && using.getItemUseAction() == EnumAction.block) {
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
            default: break;
        }
        super.renderItem(type, animItem, data);
        GL11.glPopMatrix();
    }
}
