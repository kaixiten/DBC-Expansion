package com.DBCExpansion.dbcexpansion.registry;

import com.DBCExpansion.dbcexpansion.item.*;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

public class ItemRegistry {
    public static BraveSworditem Brave_SwordItem;
    public static ZSworditem ZSwordItem;
    public static DimensionSwordItem Dimension_SwordItem;
    public static sanitem sanitem;
    public static Item ItemDaimaDragonBlock;
    public static Item ItemGTDragonBlock;

    public static void registerItems() {
        Brave_SwordItem = new BraveSworditem();GameRegistry.registerItem(Brave_SwordItem, "brave_sword");
        Dimension_SwordItem = new DimensionSwordItem();GameRegistry.registerItem(Dimension_SwordItem, "Dimension_Sword");
        ZSwordItem = new ZSworditem();GameRegistry.registerItem(ZSwordItem, "Zsword");
        sanitem = new sanitem();GameRegistry.registerItem(sanitem, "san");
        ItemDaimaDragonBlock = GameRegistry.registerItem((new DragonblockDaimaItem(blockRegistry.BlockDaimaDragonBall)).setUnlocalizedName("ItemDaimaDragonBlock"), "ItemDaimaDragonBlock", null);
        ItemGTDragonBlock = GameRegistry.registerItem((new DragonblockGTItem(blockRegistry.BlockGTDragonBall)).setUnlocalizedName("ItemGTDragonBlock"), "ItemGTDragonBlock", null);
    }
}
