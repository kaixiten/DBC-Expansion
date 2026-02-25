package com.DBCExpansion.dbcexpansion.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public class DBCExMaterial extends Material {
    public static final Material dragonblock;

    public DBCExMaterial(MapColor par1MapColor) {
        super(par1MapColor);
    }

    static {
        dragonblock = new Material(MapColor.clayColor);
    }
}
