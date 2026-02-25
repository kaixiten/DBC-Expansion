package com.DBCExpansion.dbcexpansion.client.model.item;

import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import com.DBCExpansion.dbcexpansion.item.BraveSworditem;

public class BraveSworditemModel extends AnimatedGeoModel<BraveSworditem> {
    @Override
    public ResourceLocation getModelLocation(BraveSworditem object) {
        return new ResourceLocation("dbcexpansion", "geo/brave_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(BraveSworditem object) {
        return new ResourceLocation("dbcexpansion", "textures/items/brave_sword.png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(BraveSworditem object) {
        return new ResourceLocation("dbcexpansion", "animations/brave_sword.animation.json");
    }
}
