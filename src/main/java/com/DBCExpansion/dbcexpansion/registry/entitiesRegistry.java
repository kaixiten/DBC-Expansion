package com.DBCExpansion.dbcexpansion.registry;

import JinRyuu.DragonBC.common.Npcs.ModelDragon;
import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.client.renderer.block.*;
import com.DBCExpansion.dbcexpansion.client.renderer.entity.*;
import com.DBCExpansion.dbcexpansion.client.renderer.tile.DragonBallGeoRenderer;
import com.DBCExpansion.dbcexpansion.entity.*;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import static JinRyuu.DragonBC.common.Npcs.EntitiesDBC.*;

public class entitiesRegistry {
    @SideOnly(Side.CLIENT)
    public static void client() {
        ClientRegistry.registerTileEntity(DaimaDragonBlockTile.class, "DaimaDragonBlock01TileRender", new DaimaDragonBlockRenderer());
        ClientRegistry.registerTileEntity(GTDragonBlockTile.class, "GTDragonBlock01TileRender", new GTDragonBlockRender());
        // GeckoLib 方块渲染器
        ClientRegistry.bindTileEntitySpecialRenderer(TileDragonBallGeo.class, new DragonBallGeoRenderer());
        addEntityClient(EntityDaimaPorunga.class, new RenderDaimaPorunga());
        addEntityClient(EntityDaimaPorunga2.class, new RenderDaimaPorunga2());
        addEntityClient(EntityGTDragon.class, new RenderGTDragon(new ModelDragon(), 0.5F));
        addEntityClient(EntityGTDragon2.class, new RenderGTDragon(new ModelDragon(), 0.5F));
    }
    public static void common() {
        int id = 0;
        GameRegistry.registerTileEntity(DaimaDragonBlockTile.class, "DaimaDragonBlock01Tile");
        GameRegistry.registerTileEntity(GTDragonBlockTile.class, "GTDragonBlock01Tile");
        // GeckoLib 方块 TileEntity
        GameRegistry.registerTileEntity(TileDragonBallGeo.class, "TileDragonBallGeo");
        EntityRegistry.registerModEntity(EntityDaimaPorunga.class,"DaimaPorunga",id++,DBCExpansion.instance,80, 3, true);
        EntityRegistry.registerModEntity(EntityDaimaPorunga2.class,"DaimaPorunga2",id++,DBCExpansion.instance,80, 3, true);
        EntityRegistry.registerModEntity(EntityGTDragon.class,"GTDragon",id++,DBCExpansion.instance,80, 3, true);
        EntityRegistry.registerModEntity(EntityGTDragon2.class,"GTDragon2",id++,DBCExpansion.instance,80, 3, true);
    }
}
