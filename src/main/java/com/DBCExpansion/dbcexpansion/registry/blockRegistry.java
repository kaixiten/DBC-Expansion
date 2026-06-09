package com.DBCExpansion.dbcexpansion.registry;

import com.DBCExpansion.dbcexpansion.block.BlockDragonBallGeo;
import com.DBCExpansion.dbcexpansion.client.renderer.block.DaimaDragonBlock;
import com.DBCExpansion.dbcexpansion.client.renderer.block.GTDragonBlock;
import com.DBCExpansion.dbcexpansion.entity.EntityDaimaPorunga;
import com.DBCExpansion.dbcexpansion.entity.EntityGTDragon;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

public class blockRegistry {
    public static Block BlockDaimaDragonBall;
    public static Block BlockGTDragonBall;

    // GeckoLib 渲染的新方块
    public static Block BlockGeoDaimaDragon;
    public static Block BlockGeoGTDragon;

    public static void init() {
        BlockDaimaDragonBall = (new DaimaDragonBlock()).setBlockName("BlockDaimaDragonBall").setBlockTextureName("dbcexpansion:DaimaDragonBlock");
        BlockGTDragonBall = (new GTDragonBlock()).setBlockName("BlockGTDragonBall").setBlockTextureName("dbcexpansion:GTDragonBlock");

        // GeckoLib 方块：使用 dragonball.geo.json 模型，支持多纹理、可缩放、发光
        // scale 控制放置和物品渲染的模型大小（同一值）
        BlockGeoDaimaDragon = new BlockDragonBallGeo(0.65F, "DaimaDragonBlock", EntityDaimaPorunga.class)
            .setBlockName("BlockGeoDaimaDragon");
        BlockGeoGTDragon = new BlockDragonBallGeo(0.32F, "GTDragonBlock", EntityGTDragon.class)
            .setBlockName("BlockGeoGTDragon");
    }

    public static void register() {
        GameRegistry.registerBlock(BlockDaimaDragonBall, BlockDaimaDragonBall.getUnlocalizedName());
        GameRegistry.registerBlock(BlockGTDragonBall, BlockGTDragonBall.getUnlocalizedName());

        GameRegistry.registerBlock(BlockGeoDaimaDragon, BlockGeoDaimaDragon.getUnlocalizedName());
        GameRegistry.registerBlock(BlockGeoGTDragon, BlockGeoGTDragon.getUnlocalizedName());
    }
}
