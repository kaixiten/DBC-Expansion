package com.DBCExpansion.dbcexpansion.client.renderer.item;

import com.DBCExpansion.dbcexpansion.client.model.item.ZSworditemModel;
import com.DBCExpansion.dbcexpansion.client.renderer.OutlineRenderer; // 引入修改后的 OutlineRenderer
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
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        float scale = 3.0F;
        GL11.glScalef(scale, scale, scale);
        
        boolean applyOutline = (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON);

        if (applyOutline) {
            // --- 定义仅用于 EQUPIPED 和 EQUIPPED_FIRST_PERSON 的渲染逻辑 ---
            Runnable renderModelWithTransforms = () -> {
                // 在 lambda 内部执行变换和渲染
                switch (type) {
                    case EQUIPPED: {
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
                            GL11.glRotatef(45.0F, 0F, 1F, 0F);
                            GL11.glRotatef(90.0F, 0F, 1F, 0F);
                            GL11.glRotatef(-65.0F, 0F, 0F, 1F);
                            GL11.glTranslatef(-0.9F, -0.6F, -0.5F);
                        }
                        break;
                    }

                    case EQUIPPED_FIRST_PERSON: {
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
                            GL11.glRotatef(45.0F, 0F, 1F, 0F);
                            GL11.glRotatef(25.0F, 0F, 0F, 1F);
                            GL11.glTranslatef(-0.5F, -0.9F, 0.2F);
                        } else {
                            GL11.glRotatef(45.0F, 0F, 1F, 0F);
                            GL11.glTranslatef(0.0F, -0.9F, 0.2F);
                        }
                        break;
                    }
                }
                super.renderItem(type, item, data); // 这里调用父类方法来渲染模型
            };
            // --- 渲染逻辑定义结束 ---

            // 调用 OutlineRenderer 渲染带轮廓的模型
            OutlineRenderer.renderItemOutline(renderModelWithTransforms);
        } else {
            // 如果不需要轮廓，则执行原始的渲染逻辑（包括变换）
            switch (type) {
                case ENTITY: {
                    GL11.glRotatef(90.0F, 0F, 1F, 0F);
                    GL11.glRotatef(-45.0F, 0F, 0F, 1F);
                    GL11.glTranslatef(-0.13F, -0.2F, -0.12F);
                    GL11.glScalef(0.23F, 0.23F, 0.23F);
                    break;
                }
                case INVENTORY: {
                    GL11.glRotatef(-35.0F, 0F, 1F, 0F);
                    GL11.glRotatef(-45.0F, 1F, 0F, 0F);
                    GL11.glRotatef(5.0F, 0F, 0F, 1F);
                    GL11.glTranslatef(-0.12F, 0.0F, 0.0F);
                    GL11.glScalef(0.36F, 0.36F, 0.36F);
                    break;
                }
                // 其他情况（虽然按逻辑不会到达这里，因为 applyOutline 为 false 时只有 ENTITY 和 INVENTORY）不做变换
            }
            // 直接调用父类的 renderItem 来渲染模型
            super.renderItem(type, item, data);
        }

        GL11.glPopMatrix(); // 恢复最外层的矩阵状态
    }
}
