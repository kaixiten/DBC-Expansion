package com.DBCExpansion.dbcexpansion.client.model.item;

import com.DBCExpansion.dbcexpansion.item.BraveSworditem;
import com.DBCExpansion.dbcexpansion.item.sanitem;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class sanitemModel extends AnimatedGeoModel<sanitem> {
    @Override
    public ResourceLocation getModelLocation(sanitem object) {
        return new ResourceLocation("dbcexpansion", "geo/san.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(sanitem object) {
        return new ResourceLocation("dbcexpansion", "textures/items/san.png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(sanitem object) {
        return new ResourceLocation("dbcexpansion", "animations/san.animation.json");
    }
}
