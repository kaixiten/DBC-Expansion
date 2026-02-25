package com.DBCExpansion.dbcexpansion.Handler;

import com.DBCExpansion.dbcexpansion.item.ZSworditem;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayer;

public class SwordStateHandler {

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        EntityPlayer player = event.player;
        ZSworditem.resetSwordState(player);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        ZSworditem.checkAndSyncSwordState(player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        EntityPlayer player = event.player;
        ZSworditem.resetSwordState(player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        EntityPlayer player = event.player;
        ZSworditem.checkAndSyncSwordState(player);
    }


    @SubscribeEvent
    public void onPlayerItemSwitch(cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent event) {
        EntityPlayer player = event.player;
        if (!player.worldObj.isRemote) {
            player.worldObj.scheduleBlockUpdate((int)player.posX, (int)player.posY, (int)player.posZ,
                player.worldObj.getBlock((int)player.posX, (int)player.posY, (int)player.posZ), 1);
        }
    }
}
