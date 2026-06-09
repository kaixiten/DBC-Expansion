package com.DBCExpansion.dbcexpansion.buff;

import com.DBCExpansion.dbcexpansion.config.Config;
import com.DBCExpansion.dbcexpansion.config.Configeffects;
import com.DBCExpansion.dbcexpansion.item.DimensionSwordItem;
import kamkeel.npcdbc.controllers.BonusController;
import kamkeel.npcdbc.controllers.DBCEffectController;
import kamkeel.npcdbc.data.PlayerBonus;
import kamkeel.npcdbc.data.dbcdata.DBCData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import noppes.npcs.controllers.CustomEffectController;
import noppes.npcs.controllers.data.EffectKey;
import noppes.npcs.controllers.data.PlayerEffect;
import noppes.npcs.scripted.event.player.PlayerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DimensionSword extends EXAddonEffect {

    private static final Logger LOGGER = LogManager.getLogger("DBCExpansion");

    public PlayerBonus dimensionSwordBonus;
    public float debtPerTick;
    public float maxOverloadMultiplier;
    public float debtPenaltyFactor;
    private PlayerBonus currentDynamicBonus;

    public DimensionSword() {
        name = "DimensionSword";
        langName = "effect.DimensionSword";
        id = DBCExpansioneffect.DimensionSword;
        iconX = 32;
        iconY = 0;
        length = 3600;

        // 从配置文件读取参数
        float kiDrainPerSecond = Config.dimensionSwordKiDrainPerSecond;
        if (kiDrainPerSecond <= 0) kiDrainPerSecond = 1.0f;

        debtPerTick = kiDrainPerSecond / 20.0f;
        maxOverloadMultiplier = Config.dimensionSwordMaxOverloadMultiplier;
        debtPenaltyFactor = Config.dimensionSwordDebtPenaltyFactor;

        currentDynamicBonus = null;
    }

    // --- Key 管理 ---
    private String getKiDebtKey(PlayerEffect effect) {
        int fixedIndex = DBCEffectController.DBC_EFFECT_INDEX;
        return "DBCExp_DS_KiDebt_" + fixedIndex;
    }

    private String getBodyDebtKey(PlayerEffect effect) {
        int fixedIndex = DBCEffectController.DBC_EFFECT_INDEX;
        return "DBCExp_DS_BodyDebt_" + fixedIndex;
    }

    private float getKiDebt(EntityPlayer player, PlayerEffect effect) {
        if (effect == null) return 0.0f;
        NBTTagCompound data = player.getEntityData();
        String key = getKiDebtKey(effect);
        return data.hasKey(key) ? data.getFloat(key) : 0.0f;
    }

    private float getBodyDebt(EntityPlayer player, PlayerEffect effect) {
        if (effect == null) return 0.0f;
        NBTTagCompound data = player.getEntityData();
        String key = getBodyDebtKey(effect);
        return data.hasKey(key) ? data.getFloat(key) : 0.0f;
    }

    private void setKiDebt(EntityPlayer player, PlayerEffect effect, float value) {
        if (effect == null) return;
        player.getEntityData().setFloat(getKiDebtKey(effect), value);
    }

    private void setBodyDebt(EntityPlayer player, PlayerEffect effect, float value) {
        if (effect == null) return;
        player.getEntityData().setFloat(getBodyDebtKey(effect), value);
    }

    private void removeDebtKeys(EntityPlayer player, PlayerEffect effect) {
        if (effect == null) return;
        NBTTagCompound data = player.getEntityData();
        String kKey = getKiDebtKey(effect);
        String bKey = getBodyDebtKey(effect);
        if (data.hasKey(kKey)) data.removeTag(kKey);
        if (data.hasKey(bKey)) data.removeTag(bKey);
    }

    // --- 核心逻辑 ---

    private void updateDynamicBonus(EntityPlayer player, PlayerEffect effect) {
        if (currentDynamicBonus != null) {
            BonusController.getInstance().removeBonus(player, currentDynamicBonus);
        }

        float kiDebt = getKiDebt(player, effect);
        float ratio = Math.min(kiDebt, 100.0f) / 100.0f;
        float multiplier = 1.0f + (ratio * (maxOverloadMultiplier - 1.0f));

        currentDynamicBonus = new PlayerBonus(
            name + "_dynamic", (byte) 0,
            Configeffects.getDimensionSwordStrengthBonus() * multiplier,
            Configeffects.getDimensionSwordDexterityBonus() * multiplier,
            Configeffects.getDimensionSwordWillpowerBonus() * multiplier
        );
        BonusController.getInstance().applyBonus(player, currentDynamicBonus);
    }

    @Override
    public void onAdded(EntityPlayer player, PlayerEffect playerEffect) {
        if (currentDynamicBonus != null) {
            BonusController.getInstance().removeBonus(player, currentDynamicBonus);
        }
        currentDynamicBonus = null;

        dimensionSwordBonus = new PlayerBonus(
            name,
            (byte) 0,
            Configeffects.getDimensionSwordStrengthBonus(),
            Configeffects.getDimensionSwordDexterityBonus(),
            Configeffects.getDimensionSwordWillpowerBonus()
        );
        BonusController.getInstance().applyBonus(player, dimensionSwordBonus);

        setKiDebt(player, playerEffect, 0.0f);
        setBodyDebt(player, playerEffect, 0.0f);
        updateDynamicBonus(player, playerEffect);
        syncItemState(player, true);
    }

    @Override
    public void onTick(EntityPlayer player, PlayerEffect playerEffect) {
        ItemStack held = player.getHeldItem();

        boolean valid = held != null &&
                held.getItem() instanceof DimensionSwordItem &&
                held.hasTagCompound() &&
                held.getTagCompound().getBoolean("active");

        if (!valid) {
            syncItemState(player, false);
            playerEffect.kill();
            return;
        }
        if (playerEffect.duration <= 0) return;

        float currentKi = getKiDebt(player, playerEffect);
        float currentBody = getBodyDebt(player, playerEffect);

        if (currentKi < 100.0f) {
            float nextKi = currentKi + debtPerTick;
            if (nextKi > 100.0f) {
                float overflow = nextKi - 100.0f;
                setKiDebt(player, playerEffect, 100.0f);
                setBodyDebt(player, playerEffect, currentBody + overflow);
            } else {
                setKiDebt(player, playerEffect, nextKi);
            }
        } else {
            float nextBody = currentBody + debtPerTick;
            setBodyDebt(player, playerEffect, nextBody);
        }

        updateDynamicBonus(player, playerEffect);
    }

    @Override
    public void onRemoved(EntityPlayer player, PlayerEffect playerEffect, PlayerEvent.EffectEvent.ExpirationType type) {
        cleanupEffect(player, playerEffect, true);
    }

    /**
     * 供外部（如物品切换时）强制结束效果并结算
     */
    public void forceEnd(EntityPlayer player) {
        if (player == null) return;

        EffectKey key = new EffectKey(this.id, DBCEffectController.DBC_EFFECT_INDEX);
        PlayerEffect effect = CustomEffectController.getInstance().getPlayerEffects(player).get(key);

        if (effect != null) {
            cleanupEffect(player, effect, true);
            DBCEffectController.getInstance().removeEffect(player, this.id);
            LOGGER.debug("[维度之剑] forceEnd: 已强制结束并结算。");
        } else {
            String kKey = "DBCExp_DS_KiDebt_" + DBCEffectController.DBC_EFFECT_INDEX;
            String bKey = "DBCExp_DS_BodyDebt_" + DBCEffectController.DBC_EFFECT_INDEX;
            boolean hasKeys = player.getEntityData().hasKey(kKey) || player.getEntityData().hasKey(bKey);

            if (hasKeys) {
                // 【修正】使用正确的构造函数：id, duration, level, index
                PlayerEffect dummyEffect = new PlayerEffect(this.id, 0, (byte)0, DBCEffectController.DBC_EFFECT_INDEX);
                settleDebt(player, dummyEffect);
                removeDebtKeys(player, dummyEffect);
                LOGGER.warn("[维度之剑] forceEnd: 未找到 Effect 对象但残留 Key，已强制结算并清理。");
            } else {
                LOGGER.debug("[维度之剑] forceEnd: 无效果且无残留。");
            }
        }

        if (dimensionSwordBonus != null) {
            BonusController.getInstance().removeBonus(player, dimensionSwordBonus);
            dimensionSwordBonus = null;
        }
        if (currentDynamicBonus != null) {
            BonusController.getInstance().removeBonus(player, currentDynamicBonus);
            currentDynamicBonus = null;
        }

        syncItemState(player, false);
    }

    /**
     * 统一的清理逻辑：移除增益、结算债务、删除 NBT Key
     */
    private void cleanupEffect(EntityPlayer player, PlayerEffect effect, boolean syncItem) {
        if (dimensionSwordBonus != null) {
            BonusController.getInstance().removeBonus(player, dimensionSwordBonus);
            dimensionSwordBonus = null;
        }
        if (currentDynamicBonus != null) {
            BonusController.getInstance().removeBonus(player, currentDynamicBonus);
            currentDynamicBonus = null;
        }

        if (effect != null && (getKiDebt(player, effect) > 0.001f || getBodyDebt(player, effect) > 0.001f)) {
            settleDebt(player, effect);
            removeDebtKeys(player, effect);
        }

        if (syncItem) {
            syncItemState(player, false);
        }
    }

    private void settleDebt(EntityPlayer player, PlayerEffect playerEffect) {
        float rawKiDebt = getKiDebt(player, playerEffect);
        float rawBodyDebt = getBodyDebt(player, playerEffect);

        if (rawKiDebt <= 0.001f && rawBodyDebt <= 0.001f) return;

        // 根据配置决定是否启用死亡
        if (Config.dimensionSwordDeathEnabled) {
            if (rawKiDebt >= 100.0f || rawBodyDebt >= 100.0f) {
                killPlayer(player);
                return;
            }
        }

        DBCData dbcData = DBCData.get(player);

        float finalKiPercent = rawKiDebt * debtPenaltyFactor;
        float finalBodyPercent = rawBodyDebt * debtPenaltyFactor;

        if (finalKiPercent > 0) {
            int kiCost = (int) Math.ceil(dbcData.Ki * (finalKiPercent / 100.0f));
            dbcData.Ki = Math.max(0, dbcData.Ki - kiCost);
        }

        if (finalBodyPercent > 0) {
            int bodyCost = (int) Math.ceil(dbcData.Body * (finalBodyPercent / 100.0f));
            dbcData.Body = Math.max(0, dbcData.Body - bodyCost);
        }

        LOGGER.info(String.format("[维度之剑] 结算 -> Ki债务:%.1f%% (扣除%.1f%%), Body债务:%.1f%% (扣除%.1f%%)",
                rawKiDebt, finalKiPercent, rawBodyDebt, finalBodyPercent));

        if (!player.worldObj.isRemote) {
            dbcData.saveNBTData(true);
        }
    }

    private void killPlayer(EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        player.setHealth(0.0F);
        LOGGER.info("[维度之剑] 代价已满，玩家死亡。");
    }

    private void syncItemState(EntityPlayer player, boolean isActive) {
        ItemStack heldItem = player.getHeldItem();
        if (heldItem != null && heldItem.getItem() instanceof DimensionSwordItem) {
            if (!heldItem.hasTagCompound()) heldItem.setTagCompound(new NBTTagCompound());
            NBTTagCompound tag = heldItem.getTagCompound();
            tag.setBoolean("active", isActive);
            player.inventory.markDirty();
        }
    }
}
