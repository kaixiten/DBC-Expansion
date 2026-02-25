package com.DBCExpansion.dbcexpansion.client.renderer.item;

import JinRyuu.DragonBC.common.Render.DragonBlock01Model;
import JinRyuu.JRMCore.JRMCoreClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class DragonBlockItemRender implements IItemRenderer {
    private final DragonBlock01Model aModel = new DragonBlock01Model();

    private final float t;

    public DragonBlockItemRender(float t) {
        this.t = t;
    }

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return (type != IItemRenderer.ItemRenderType.INVENTORY);
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return false;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        ResourceLocation tx = new ResourceLocation("dbcexpansion:GTDragonBlock.png");
        JRMCoreClient.mc.getTextureManager().bindTexture(tx);
        GL11.glScalef(this.t, this.t, this.t);
        GL11.glTranslatef(((type == IItemRenderer.ItemRenderType.ENTITY) ? 0.1F : 0.5F) + -0.08F * this.t, -0.9F - 0.1F * this.t, 0.0F);
        if (type == IItemRenderer.ItemRenderType.INVENTORY) {
            GL11.glTranslatef(7.0F - (this.t - 1.0F) * 3.0F, -15.5F - (this.t - 1.0F) * 2.0F, 0.0F);
            GL11.glScalef(17.0F, 17.0F, 17.0F);
        }
        float h1 = 1.0F;
        GL11.glColor3f(h1, h1, h1);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(2884);
        this.aModel.render();
        GL11.glDisable(3042);
        GL11.glPopMatrix();
    }
}
