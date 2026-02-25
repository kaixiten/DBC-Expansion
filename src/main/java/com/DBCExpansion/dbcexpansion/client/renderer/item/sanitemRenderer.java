package com.DBCExpansion.dbcexpansion.client.renderer.item;

import com.DBCExpansion.dbcexpansion.client.model.item.sanitemModel;
import com.DBCExpansion.dbcexpansion.item.BraveSworditem;
import com.DBCExpansion.dbcexpansion.item.sanitem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import software.bernie.example.client.model.item.JackInTheBoxModel;
import software.bernie.example.item.JackInTheBoxItem;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public class sanitemRenderer extends GeoItemRenderer<sanitem> {
    public sanitemRenderer() {
        super(new sanitemModel());
    }
    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        float scale = 3.5F;
        GL11.glScalef(scale, scale, scale);
        switch (type) {
            case EQUIPPED: { // 第三人称持剑
                GL11.glRotatef(45.0F, 0F, 1F, 0F);
                GL11.glTranslatef(-0.5F, -0.45F, -0.2F);
                break;
            }
            case EQUIPPED_FIRST_PERSON: { // 第一人称
                GL11.glRotatef(45.0F, 0F, 1F, 0F);
                GL11.glTranslatef(-0.3F, -0.6F, 0.0F);
                break;
            }
            case ENTITY: { // 掉落物
                GL11.glTranslatef(0.0F, -1.05F, 0.0F);
                GL11.glScalef(0.3F, 0.3F, 0.3F);
                break;
            }
            case INVENTORY: { // 物品栏展示
                GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                GL11.glScalef(0.25F, 0.25F, 0.25F);
                break;
            }
            default:
                break;
        }

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_LIGHTING); // 关闭光照，让模型全亮
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        this.render((sanitem) item.getItem(), item);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }
}
