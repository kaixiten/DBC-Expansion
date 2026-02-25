package com.DBCExpansion.dbcexpansion.buff;

import kamkeel.npcdbc.data.effects.AddonEffect;
import noppes.npcs.api.handler.data.ICustomEffect;

public class EXAddonEffect extends AddonEffect {
    public String langName;

    public EXAddonEffect() {
        this.icon = "dbcexpansion:textures/Buff/icons.png";
        this.index = 1;
    }

    public int getWidth() {
        return 16;
    }

    public int getHeight() {
        return 16;
    }

    public String getIcon() {
        return this.icon;
    }

    public String getLangName() {
        return this.langName;
    }

    public ICustomEffect save() {
        return this;
    }
}
