package com.DBCExpansion.dbcexpansion.Handler;

import com.DBCExpansion.dbcexpansion.buff.Weight;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class AttackDetectionHandler {

    /**
     * 监听玩家攻击事件
     */
    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (player == null || player.worldObj.isRemote) return;
        Weight.incrementAttackIfHasEffect(player);
    }
}
