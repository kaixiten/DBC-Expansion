package com.DBCExpansion.dbcexpansion.Handler;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerLoginEventHandler {

    private static final Logger LOGGER = LogManager.getLogger("DBCExpansion");

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP player)) return;

        if (player instanceof FakePlayer) {
            LOGGER.info("跳过假玩家 - " + player.getDisplayName());
            return;
        }

        LOGGER.info("玩家登录: {}", player.getDisplayName());
    }
}
