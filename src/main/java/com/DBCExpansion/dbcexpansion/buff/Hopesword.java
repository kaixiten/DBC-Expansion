package com.DBCExpansion.dbcexpansion.buff;

import com.DBCExpansion.dbcexpansion.config.Configeffects;
import com.DBCExpansion.dbcexpansion.item.BraveSworditem;
import kamkeel.npcdbc.controllers.BonusController;
import kamkeel.npcdbc.data.PlayerBonus;
import kamkeel.npcdbc.data.PlayerDBCInfo;
import kamkeel.npcdbc.data.dbcdata.DBCData;
import kamkeel.npcdbc.util.PlayerDataUtil;
import net.minecraft.entity.player.EntityPlayer;
import noppes.npcs.controllers.data.PlayerEffect;
import noppes.npcs.scripted.event.player.PlayerEvent;

public class Hopesword extends EXAddonEffect {
    public float kiToDrain;
    public PlayerBonus hopeswordBonus;

    public Hopesword() {
        name = "Hopesword";
        langName = "effect.Hopesword";
        id = DBCExpansioneffect.Hopesword;
        iconX = 0;
        iconY = 0;
        length = 3600;
        hopeswordBonus = new PlayerBonus(
            name,
            (byte) 0,
            Configeffects.getHopeswordStrengthBonus(),    // 力量加成
            Configeffects.getHopeswordDexterityBonus(),   // 敏捷加成
            Configeffects.getHopeswordWillpowerBonus()    // 意志力加成
        );

        kiToDrain = Configeffects.getHopeswordKiDrain();  // 气消耗
    }

    public void forceEnd(EntityPlayer player) {
        BonusController.getInstance().removeBonus(player, hopeswordBonus);
    }

    @Override
    public void onAdded(EntityPlayer player, PlayerEffect playerEffect) {
        BonusController.getInstance().applyBonus(player, hopeswordBonus);
        PlayerDBCInfo c = PlayerDataUtil.getDBCInfo(player);
        c.updateClient();
    }

    @Override
    public void onTick(EntityPlayer player, PlayerEffect playerEffect) {
        BraveSworditem.checkAndRemoveEffect(player);
        DBCData dbcData = DBCData.get(player);
        dbcData.stats.restoreKiPercent(kiToDrain);
        if (dbcData.Ki <= 0)
            playerEffect.kill();
    }

    @Override
    public void onRemoved(EntityPlayer player, PlayerEffect playerEffect, PlayerEvent.EffectEvent.ExpirationType type) {
        BonusController.getInstance().removeBonus(player, hopeswordBonus);
    }
}
