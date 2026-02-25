package com.DBCExpansion.dbcexpansion.client.renderer;

import kamkeel.npcdbc.client.ClientConstants;
import kamkeel.npcdbc.client.shader.ShaderHelper;
import kamkeel.npcdbc.client.shader.ShaderResources;
import kamkeel.npcdbc.client.shader.PostProcessing;

import static kamkeel.npcdbc.client.shader.ShaderHelper.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

public class OutlineRenderer {

    public static void renderItemOutline(Runnable renderItemFunc) {
        if (renderItemFunc == null) {
            System.err.println("renderItemOutline: renderItemFunc is null!");
            return;
        }
        ClientConstants.renderingOutline = true;
        PostProcessing.startBlooming(false);
        glEnable(GL_STENCIL_TEST);
        int stencilId = 1;
        glStencilFunc(GL_ALWAYS, stencilId, 0xFF);
        glStencilOp(GL_KEEP, GL_KEEP, GL_REPLACE);
        glDisable(GL_BLEND);
        glDisable(GL_LIGHTING);
        glDisable(GL_TEXTURE_2D);
        glDepthMask(true);
        glPushMatrix();
        renderItemFunc.run();
        glPopMatrix();
        glStencilFunc(GL_EQUAL, stencilId, 0xFF);
        glStencilOp(GL_KEEP, GL_KEEP, GL_KEEP);

        useShader(ShaderHelper.outline, () -> {
            uniformTexture("noiseTexture", 2, ShaderResources.PERLIN_NOISE);
            int innerColorR = 255;
            int innerColorG = 255;
            int innerColorB = 255;
            int innerColorA = 255;
            glUniform4f(glGetUniformLocation(ShaderHelper.outline, "innerColor"),
                (float) innerColorR / 255.0f, (float) innerColorG / 255.0f,
                (float) innerColorB / 255.0f, (float) innerColorA / 255.0f);
            int outerColorR = 25;
            int outerColorG = 240;
            int outerColorB = 250;
            int outerColorA = 255;
            glUniform4f(glGetUniformLocation(ShaderHelper.outline, "outerColor"),
                (float) outerColorR / 255.0f, (float) outerColorG / 255.0f,
                (float) outerColorB / 255.0f, (float) outerColorA / 255.0f);
            glUniform1f(glGetUniformLocation(ShaderHelper.outline, "noiseSize"), 0.5f); // 噪点大小
            glUniform1f(glGetUniformLocation(ShaderHelper.outline, "range"), 0.2f); // 颜色过渡范围
            glUniform1f(glGetUniformLocation(ShaderHelper.outline, "threshold"), 0.5f); // 颜色插值阈值
            glUniform1f(glGetUniformLocation(ShaderHelper.outline, "noiseSpeed"), 0.1f); // 噪点动画速度
            glUniform1f(glGetUniformLocation(ShaderHelper.outline, "throbSpeed"), 0.0f); // 脉动速度
        });

        float outlineScaleFactor = 1.0f;
        glPushMatrix();
        glScalef(outlineScaleFactor, outlineScaleFactor, outlineScaleFactor);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_LIGHTING);
        glDisable(GL_TEXTURE_2D);
        renderItemFunc.run();
        glPopMatrix();
        releaseShader();
        PostProcessing.endBlooming();
        glDisable(GL_STENCIL_TEST);
        glDisable(GL_BLEND);
        glEnable(GL_LIGHTING);
        glEnable(GL_TEXTURE_2D);
        glDepthMask(true);
        ClientConstants.renderingOutline = false;
    }
}
