package com.DBCExpansion.dbcexpansion;

import com.DBCExpansion.dbcexpansion.client.renderer.item.*;
import com.DBCExpansion.dbcexpansion.registry.ItemRegistry;
import com.DBCExpansion.dbcexpansion.registry.entitiesRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.client.MinecraftForgeClient;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        entitiesRegistry.client();
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        registerRenderers();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    @Override
    public void serverStarting(FMLServerStartingEvent event) {
        super.serverStarting(event);
    }

    private void registerRenderers() {
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.ZSwordItem, new ZSworditemRenderer());
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.Dimension_SwordItem, new DimensionSworditemRenderer());
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.Brave_SwordItem, new BraveSworditemRenderer());
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.sanitem, new sanitemRenderer());
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.ItemDaimaDragonBlock, new DragonBlockItemRender2(2.0F));
        MinecraftForgeClient.registerItemRenderer(ItemRegistry.ItemGTDragonBlock, new DragonBlockItemRender(1.0F));
    }
}
