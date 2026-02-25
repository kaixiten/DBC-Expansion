package com.DBCExpansion.dbcexpansion.client.renderer.entity;

import JinRyuu.DragonBC.common.Npcs.ModelPorunga;
import JinRyuu.DragonBC.common.Npcs.RenderDBC;
import com.DBCExpansion.dbcexpansion.client.model.entity.ModelPorungaNinjin;
import com.DBCExpansion.dbcexpansion.entity.EntityDaimaPorunga2;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Random;

public class RenderDaimaPorunga2 extends RenderDBC {
    private ModelPorunga aModel;

    public RenderDaimaPorunga2() {
        super((ModelBase)new ModelPorunga(), 1.5F);
        this.aModel = new ModelPorunga();
        this.aModel.whis_granted = true;
    }

    public void renderPorunga(EntityDaimaPorunga2 par1Entity, double par2, double par4, double par6, float par8, float par9) {
        GL11.glPushMatrix();
        float var13 = handleRotationFloat((EntityLivingBase)par1Entity, par9);
        float size = handleSizeFloat((Entity)par1Entity, par9);
        Random rand = new Random();
        float randfloat = (float)(rand.nextInt(5) * 0.1D);
        float var20 = size;
        GL11.glTranslatef((float)par2 + 0.0F, (float)par4 + 3.5F, (float)par6 + 0.0F);
        GL11.glRotatef(-(par1Entity.prevRotationYaw + (par1Entity.rotationYaw - par1Entity.prevRotationYaw) * par9 - 180.0F), 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        ResourceLocation txx = new ResourceLocation("dbcexpansion:textures/entity/daimaporunga.png");
        this.renderManager.renderEngine.bindTexture(txx);
        GL11.glEnable(2977);
        GL11.glPushMatrix();
        GL11.glScalef(var20, var20, var20);
        this.aModel.renderModel2((Entity)par1Entity, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopMatrix();
    }

    protected float handleRotationFloat(Entity par1Entity, float par2) {
        return par1Entity.ticksExisted + par2;
    }

    protected float handleSizeFloat(Entity par1Entity, float par2) {
        float ticksExsisted = 3.0F - par1Entity.ticksExisted * 0.02F;
        if (ticksExsisted < 0.0F)
            ticksExsisted = 0.0F;
        return ticksExsisted;
    }

    public void doRender(Entity par1Entity, double par2, double par4, double par6, float par8, float par9) {
        renderPorunga((EntityDaimaPorunga2)par1Entity, par2, par4, par6, par8, par9);
    }
}
