package com.DBCExpansion.dbcexpansion.mixin.date;

import com.DBCExpansion.dbcexpansion.buff.DBCExpansioneffect;
import com.DBCExpansion.dbcexpansion.buff.Hopesword;
import com.DBCExpansion.dbcexpansion.buff.Weight;
import com.DBCExpansion.dbcexpansion.buff.DimensionSword;
import kamkeel.npcdbc.controllers.DBCEffectController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(DBCEffectController.class)
public class MixinDBCEffectController {

    @Inject(method = "load", at = @At("TAIL"))
    private void onLoad(CallbackInfo ci) {
        DBCEffectController controller = (DBCEffectController) (Object) this;

        controller.standardEffects.put(DBCExpansioneffect.Hopesword, new Hopesword());
        controller.standardEffects.put(DBCExpansioneffect.Weight, new Weight());
        controller.standardEffects.put(DBCExpansioneffect.DimensionSword, new DimensionSword());
    }
}
