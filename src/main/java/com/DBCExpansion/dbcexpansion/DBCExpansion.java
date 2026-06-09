package com.DBCExpansion.dbcexpansion;

import com.DBCExpansion.dbcexpansion.Handler.AttackDetectionHandler;
import com.DBCExpansion.dbcexpansion.config.*;
import com.DBCExpansion.dbcexpansion.Handler.PlayerLoginEventHandler;
import com.DBCExpansion.dbcexpansion.Handler.SwordStateHandler;
import com.DBCExpansion.dbcexpansion.gui.GuiHandler;
import com.DBCExpansion.dbcexpansion.network.ConfigDataPacket;
import com.DBCExpansion.dbcexpansion.network.ConfigRequestPacket;
import com.DBCExpansion.dbcexpansion.network.JRMCorePacket;
import com.DBCExpansion.dbcexpansion.network.JRMCorePacketHandler;
import com.DBCExpansion.dbcexpansion.network.RewardExecutionPacket;
import com.DBCExpansion.dbcexpansion.network.RewardExecutionResultPacket;
import com.DBCExpansion.dbcexpansion.registry.blockRegistry;
import com.DBCExpansion.dbcexpansion.registry.entitiesRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import com.DBCExpansion.dbcexpansion.registry.ItemRegistry;

import java.io.File;

@Mod(modid = DBCExpansion.MODID, version = Tags.VERSION, name = "DBCExpansion", acceptedMinecraftVersions = "[1.7.10]")
public class DBCExpansion {

    public static final String MODID = "dbcexpansion";
    public static final Logger LOG = LogManager.getLogger(MODID);
    public static CreativeTabs dbcexpansionItemGroup;
    public static SimpleNetworkWrapper network;

    @Mod.Instance(MODID)
    public static DBCExpansion instance;

    @SidedProxy(clientSide = "com.DBCExpansion.dbcexpansion.ClientProxy", serverSide = "com.DBCExpansion.dbcexpansion.CommonProxy")
    public static CommonProxy proxy;

    public static CreativeTabs getDBCExpansionItemGroup() {
        if (dbcexpansionItemGroup == null) {
            dbcexpansionItemGroup = new CreativeTabs("tabDBCExpansion") {
                @Override
                @SideOnly(Side.CLIENT)
                public Item getTabIconItem() {
                    return ItemRegistry.ItemDaimaDragonBlock;
                }

                @Override
                @SideOnly(Side.CLIENT)
                public String getTranslatedTabLabel() {
                    return "DBC Expansion";
                }
            };
        }
        return dbcexpansionItemGroup;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        getDBCExpansionItemGroup();
        blockRegistry.init();
        blockRegistry.register();
        ItemRegistry.registerItems();
        entitiesRegistry.common();
        network = NetworkRegistry.INSTANCE.newSimpleChannel("DBCEXChannel");

        // 注册网络数据包
        network.registerMessage(JRMCorePacketHandler.class, JRMCorePacket.class, 0, Side.SERVER);
        network.registerMessage(ConfigRequestPacket.Handler.class, ConfigRequestPacket.class, 1, Side.SERVER);
        network.registerMessage(ConfigDataPacket.Handler.class, ConfigDataPacket.class, 2, Side.CLIENT);
        network.registerMessage(RewardExecutionPacket.Handler.class, RewardExecutionPacket.class, 3, Side.SERVER);
        network.registerMessage(RewardExecutionResultPacket.Handler.class, RewardExecutionResultPacket.class, 4, Side.CLIENT);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());

        // 初始化统一奖励管理器
        UnifiedRewardManager.initAll();

        File dbcexpansionDir = new File(event.getModConfigurationDirectory(), "dbcexpansion");
        if (!dbcexpansionDir.exists()) {
            dbcexpansionDir.mkdirs();
        }
        Configeffects.init(dbcexpansionDir);
        Config.init(dbcexpansionDir);
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new PlayerLoginEventHandler());
        AttackDetectionHandler attackHandler = new AttackDetectionHandler();
        MinecraftForge.EVENT_BUS.register(attackHandler);
        SwordStateHandler stateHandler = new SwordStateHandler();
        MinecraftForge.EVENT_BUS.register(stateHandler);
        FMLCommonHandler.instance().bus().register(stateHandler);
        proxy.init(event);
    }
}
