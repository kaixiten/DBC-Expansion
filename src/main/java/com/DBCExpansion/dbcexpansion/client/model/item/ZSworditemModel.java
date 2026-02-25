package com.DBCExpansion.dbcexpansion.client.model.item;

import com.DBCExpansion.dbcexpansion.item.ZSworditem;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class ZSworditemModel extends AnimatedGeoModel<ZSworditem> {
    @Override
    public ResourceLocation getModelLocation(ZSworditem object) {
        return new ResourceLocation("dbcexpansion", "geo/Z_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(ZSworditem object) {
        return new ResourceLocation("dbcexpansion", "textures/items/Z_sword.png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(ZSworditem object) {
        return new ResourceLocation("dbcexpansion", "animations/Z_sword.animation.json");
    }
}
