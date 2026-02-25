package com.DBCExpansion.dbcexpansion.buff;

import com.DBCExpansion.dbcexpansion.config.Configeffects;
import com.DBCExpansion.dbcexpansion.item.DimensionSwordItem;
import kamkeel.npcdbc.controllers.BonusController;
import kamkeel.npcdbc.data.PlayerBonus;
import kamkeel.npcdbc.data.PlayerDBCInfo;
import kamkeel.npcdbc.data.dbcdata.DBCData;
import kamkeel.npcdbc.util.PlayerDataUtil;
import net.minecraft.entity.player.EntityPlayer;
import noppes.npcs.controllers.data.PlayerEffect;
import noppes.npcs.scripted.event.player.PlayerEvent;

public class DimensionSword extends EXAddonEffect {
    public float kiToDrain;
    public PlayerBonus DimensionSwordBonus;

    public DimensionSword() {
        name = "DimensionSword";
        langName = "effect.DimensionSword";
        id = DBCExpansioneffect.DimensionSword;
        iconX = 32;
        iconY = 0;
        length = 300; // 最大持续时间，但可以通过物品提前结束
        DimensionSwordBonus = new PlayerBonus(
            name,
            (byte) 0,
            Configeffects.getDimensionSwordStrengthBonus(),    // 力量加成
            Configeffects.getDimensionSwordDexterityBonus(),   // 敏捷加成
            Configeffects.getDimensionSwordWillpowerBonus()    // 意志力加成
        );

        kiToDrain = Configeffects.getDimensionSwordKiDrain();  // 气消耗
    }

    public void forceEnd(EntityPlayer player) {
        BonusController.getInstance().removeBonus(player, DimensionSwordBonus);
    }

    @Override
    public void onAdded(EntityPlayer player, PlayerEffect playerEffect) {
        BonusController.getInstance().applyBonus(player, DimensionSwordBonus);
        PlayerDBCInfo c = PlayerDataUtil.getDBCInfo(player);
        c.updateClient();
    }

    @Override
    public void onTick(EntityPlayer player, PlayerEffect playerEffect) {
        DimensionSwordItem.checkAndRemoveEffect(player);
        DBCData dbcData = DBCData.get(player);
        dbcData.stats.restoreKiPercent(kiToDrain);
        if (dbcData.Ki <= 0)
            playerEffect.kill();
    }

    @Override
    public void onRemoved(EntityPlayer player, PlayerEffect playerEffect, PlayerEvent.EffectEvent.ExpirationType type) {
        BonusController.getInstance().removeBonus(player, DimensionSwordBonus);
    }
}
