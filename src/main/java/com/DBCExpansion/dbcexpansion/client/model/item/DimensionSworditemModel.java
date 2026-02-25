package com.DBCExpansion.dbcexpansion.client.model.item;

import com.DBCExpansion.dbcexpansion.item.BraveSworditem;
import com.DBCExpansion.dbcexpansion.item.DimensionSwordItem;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class DimensionSworditemModel extends AnimatedGeoModel<DimensionSwordItem> {
    @Override
    public ResourceLocation getModelLocation(DimensionSwordItem object) {
        return new ResourceLocation("dbcexpansion", "geo/Dimension_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(DimensionSwordItem object) {
        return new ResourceLocation("dbcexpansion", "textures/items/Dimension_sword.png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(DimensionSwordItem object) {
        return new ResourceLocation("dbcexpansion", "animations/Dimension_sword.animation.json");
    }
}
