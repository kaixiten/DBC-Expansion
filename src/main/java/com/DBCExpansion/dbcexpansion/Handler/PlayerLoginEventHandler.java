package com.DBCExpansion.dbcexpansion.Handler;

import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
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

        // 登录时预推送所有龙类型的服务端配置，这样玩家打开 GUI 时无需等待
        for (UnifiedRewardManager.DragonType type : UnifiedRewardManager.DragonType.values()) {
            UnifiedRewardManager.sendConfigToClient(player, type);
        }
        LOGGER.debug("已向玩家 {} 推送所有神龙配置", player.getDisplayName());
    }
}
