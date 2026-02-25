package com.DBCExpansion.dbcexpansion.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class UnifiedGuiButton extends GuiButton {
    private final String buttonTexturePath;

    public UnifiedGuiButton(int par1, int par2, int par3, int par4, int par5, String par6Str, String buttonTexturePath) {
        super(par1, par2, par3, par4, par5, par6Str);
        this.visible = true;
        this.enabled = true;
        this.buttonTexturePath = buttonTexturePath;
    }

    @Override
    public void drawButton(Minecraft par1Minecraft, int par2, int par3) {
        if (this.visible) {
            FontRenderer var4 = par1Minecraft.fontRenderer;
            ResourceLocation txx = new ResourceLocation(buttonTexturePath);
            par1Minecraft.getTextureManager().bindTexture(txx);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.field_146123_n = (par2 >= this.xPosition && par3 >= this.yPosition && par2 < this.xPosition + this.width && par3 < this.yPosition + this.height);
            int var5 = getHoverState(this.field_146123_n);
            drawTexturedModalRect(this.xPosition, this.yPosition, 0, 46 + var5 * 20, this.width / 2, this.height);
            drawTexturedModalRect(this.xPosition + this.width / 2, this.yPosition, 200 - this.width / 2, 46 + var5 * 20, this.width / 2, this.height);
            mouseDragged(par1Minecraft, par2, par3);
            int var6 = 14737632;
            if (!this.enabled) {
                var6 = -6250336;
            } else if (this.field_146123_n) {
                var6 = 16777120;
            }
            drawCenteredString(var4, this.displayString, this.xPosition + this.width / 2, this.yPosition + (this.height - 8) / 2, var6);
        }
    }
}
