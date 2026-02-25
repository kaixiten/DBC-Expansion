package com.DBCExpansion.dbcexpansion.registry;

import com.DBCExpansion.dbcexpansion.client.renderer.block.DaimaDragonBlock;
import com.DBCExpansion.dbcexpansion.client.renderer.block.GTDragonBlock;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

public class blockRegistry {
    public static Block BlockDaimaDragonBall;
    public static Block BlockGTDragonBall;

    public static void init() {
        BlockDaimaDragonBall = (new DaimaDragonBlock()).setBlockName("BlockDaimaDragonBall").setBlockTextureName("dbcexpansion:DaimaDragonBlock");
        BlockGTDragonBall = (new GTDragonBlock()).setBlockName("BlockGTDragonBall").setBlockTextureName("dbcexpansion:GTDragonBlock");
    }

    public static void register() {
        GameRegistry.registerBlock(BlockDaimaDragonBall, BlockDaimaDragonBall.getUnlocalizedName());
        GameRegistry.registerBlock(BlockGTDragonBall, BlockGTDragonBall.getUnlocalizedName());
    }
}
