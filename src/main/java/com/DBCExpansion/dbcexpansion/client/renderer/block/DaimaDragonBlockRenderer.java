package com.DBCExpansion.dbcexpansion.client.renderer.block;

import JinRyuu.DragonBC.common.Render.DragonBlock01Model;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DaimaDragonBlockRenderer extends TileEntitySpecialRenderer {
    private DragonBlock01Model aModel = new DragonBlock01Model();

    public void renderAModelAt(DaimaDragonBlockTile tileentity, double d, double d1, double d2, float f) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)d + 0.5F, (float)d1 + 3.01F, (float)d2 + 0.5F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        ResourceLocation tx = new ResourceLocation("dbcexpansion:DaimaDragonBlock.png");
        bindTexture(tx);
        GL11.glEnable(2977);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glPushMatrix();
        this.aModel.renderModel(0.0625F);
        GL11.glPopMatrix();
        GL11.glDisable(3042);
        GL11.glPopMatrix();
    }

    public void renderTileEntityAt(TileEntity tileentity, double d, double d1, double d2, float f) {
        renderAModelAt((DaimaDragonBlockTile)tileentity, d, d1, d2, f);
    }
}
