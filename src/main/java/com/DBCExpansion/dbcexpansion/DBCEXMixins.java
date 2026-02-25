package com.DBCExpansion.dbcexpansion;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@LateMixin
public class DBCEXMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.DBCExpansion.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        mixins.add("date.MixinDBCEffectController");
        mixins.add("date.MixinEntityDragon");
        mixins.add("date.MixinEntityPorunga");
        return mixins;
    }
}
