package com.DBCExpansion.dbcexpansion.buff;

import com.DBCExpansion.dbcexpansion.config.Config;
import com.DBCExpansion.dbcexpansion.item.ZSworditem;
import kamkeel.npcdbc.data.PlayerDBCInfo;
import kamkeel.npcdbc.data.dbcdata.DBCData;
import kamkeel.npcdbc.data.effects.AddonEffect;
import kamkeel.npcdbc.util.PlayerDataUtil;
import JinRyuu.JRMCore.JRMCoreH;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import noppes.npcs.controllers.data.PlayerEffect;
import noppes.npcs.scripted.event.player.PlayerEvent;
import kamkeel.npcdbc.controllers.DBCEffectController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Weight extends EXAddonEffect {
    private static final int GRAVITY_DURATION = 3;
    private static final int UPDATE_INTERVAL = 20;
    private static final float MIN_GRAVITY_MULTIPLIER = 1.0f;
    private static final float STAMINA_THRESHOLD_FACTOR = 3.5f;
    private static final float ATTRIBUTE_BASELINE = 60.0f;
    private static final float LEVEL_DIVISOR = 5.0f;
    private static final int MAX_TP_CAP = 2000000000;
    private static final long PENALTY_DURATION_MS = 1000L;

    private static final Map<UUID, PlayerGravityData> playerDataMap = new ConcurrentHashMap<>();

    private static class PlayerGravityData {
        int attackCount = 0;
        boolean isActive = false;
        float gravityMultiplier = MIN_GRAVITY_MULTIPLIER;
        int lastDexValue = 0;
        long penaltyEndTime = 0;
    }

    public Weight() {
        name = "Weight";
        langName = "effect.Weight";
        id = DBCExpansioneffect.Weight;
        iconX = 16;
        iconY = 0;
        length = 360000;
    }

    private PlayerGravityData getPlayerData(EntityPlayer player) {
        return playerDataMap.computeIfAbsent(player.getUniqueID(), k -> new PlayerGravityData());
    }

    private void removePlayerData(EntityPlayer player) {
        playerDataMap.remove(player.getUniqueID());
    }

    public void calculateGravityFromDex(EntityPlayer player) {
        DBCData dbcData = DBCData.get(player);
        int dexValue = dbcData.DEX;
        PlayerGravityData data = getPlayerData(player);
        data.lastDexValue = dexValue;

        float calculatedGravity = dexValue * Config.gravityCalculationRatio;
        data.gravityMultiplier = Math.max(MIN_GRAVITY_MULTIPLIER, (int) calculatedGravity);
    }

    public boolean isActive(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        return !isInPenaltyState(player) && data.isActive;
    }

    @Override
    public void onAdded(EntityPlayer player, PlayerEffect playerEffect) {
        PlayerDBCInfo dbcInfo = PlayerDataUtil.getDBCInfo(player);
        dbcInfo.updateClient();

        PlayerGravityData data = getPlayerData(player);
        if (isInPenaltyState(player)) {
            data.isActive = false;
            return;
        }

        data.isActive = true;
        calculateGravityFromDex(player);
        applyGravityEffect(player);
        resetAttackCount(player);
    }

    @Override
    public void onTick(EntityPlayer player, PlayerEffect playerEffect) {
        ZSworditem.checkAndRemoveEffect(player);
        PlayerGravityData data = getPlayerData(player);

        // 处理惩罚状态
        if (isInPenaltyState(player)) {
            if (System.currentTimeMillis() >= data.penaltyEndTime) {
                data.penaltyEndTime = 0;
            } else {
                if (data.isActive) {
                    data.isActive = false;
                    removeGravityEffect(player);
                }
                return;
            }
        }

        if (data.isActive) {
            if (player.ticksExisted % UPDATE_INTERVAL == 0) {
                updateGravityTimestamp(player);
            }

            if (!isGravityActive(player)) {
                applyGravityEffect(player);
            }

            updateGravityIfDexChanged(player);
        } else {
            if (isGravityStillApplied(player)) {
                removeGravityEffect(player);
            }
        }
    }

    @Override
    public void onRemoved(EntityPlayer player, PlayerEffect playerEffect, PlayerEvent.EffectEvent.ExpirationType type) {
        PlayerGravityData data = getPlayerData(player);
        data.isActive = false;
        data.penaltyEndTime = 0;
        removeGravityEffect(player);
        removePlayerData(player);
        ZSworditem.resetSwordState(player);
    }

    private void applyGravityEffect(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return;
        JRMCoreH.setFloat(data.gravityMultiplier, player, "jrmcGravForce");
        int currentEpoch = getCurrentEpoch() + GRAVITY_DURATION;
        JRMCoreH.setInt(currentEpoch, player, "jrmcGravZoneLast");
    }

    private void removeGravityEffect(EntityPlayer player) {
        JRMCoreH.setFloat(MIN_GRAVITY_MULTIPLIER, player, "jrmcGravForce");
        int currentEpoch = getCurrentEpoch() - 1;
        JRMCoreH.setInt(currentEpoch, player, "jrmcGravZoneLast");
    }

    private void updateGravityTimestamp(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return;
        int currentEpoch = getCurrentEpoch() + GRAVITY_DURATION;
        JRMCoreH.setInt(currentEpoch, player, "jrmcGravZoneLast");
    }

    private boolean isGravityActive(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return false;
        float currentGravity = JRMCoreH.getFloat(player, "jrmcGravForce");
        int lastGravTime = JRMCoreH.getInt(player, "jrmcGravZoneLast");
        int currentTime = getCurrentEpoch();
        return currentGravity == data.gravityMultiplier && lastGravTime > currentTime;
    }

    private boolean isGravityStillApplied(EntityPlayer player) {
        float currentGravity = JRMCoreH.getFloat(player, "jrmcGravForce");
        int lastGravTime = JRMCoreH.getInt(player, "jrmcGravZoneLast");
        int currentTime = getCurrentEpoch();
        return currentGravity != MIN_GRAVITY_MULTIPLIER && lastGravTime > currentTime;
    }

    private void updateGravityIfDexChanged(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return;

        DBCData dbcData = DBCData.get(player);
        int currentDex = dbcData.DEX;

        if (currentDex != data.lastDexValue) {
            float expectedGravity = Math.max(MIN_GRAVITY_MULTIPLIER,
                    (int) (currentDex * Config.gravityCalculationRatio));

            if (expectedGravity != data.gravityMultiplier) {
                data.gravityMultiplier = expectedGravity;
                data.lastDexValue = currentDex;
                applyGravityEffect(player);
            }
        }
    }

    private int getCurrentEpoch() {
        return (int) (System.currentTimeMillis() / 1000L);
    }

    public void incrementAttackCount(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return;

        handleStaminaConsumption(player, data);
        handleEnergyConsumption(player);

        data.attackCount++;
        if (data.attackCount >= Config.requiredAttacks) {
            giveReward(player);
            data.attackCount = 0;
        }
    }

    private void handleStaminaConsumption(EntityPlayer player, PlayerGravityData data) {
        if (!Config.enableExtraStaminaCost) return;

        DBCData dbcData = DBCData.get(player);
        int currentStamina = dbcData.Stamina;
        int constitution = dbcData.CON;
        float minStaminaThreshold = constitution * STAMINA_THRESHOLD_FACTOR * 0.01f;

        if (currentStamina <= minStaminaThreshold) {
            if (Config.enableStaminaPenaltyEffect) {
                applyStaminaPenalty(player, data);
            }
            return;
        }

        // 计算体力消耗
        float staminaConstitutionValue = currentStamina / STAMINA_THRESHOLD_FACTOR;
        float constitutionDifference = staminaConstitutionValue - constitution;
        float adjustedCostPercentage = calculateAdjustedCostPercentage(constitutionDifference);

        int staminaCost = Math.max(1, (int) (currentStamina * adjustedCostPercentage));
        int actualCost = Math.min(currentStamina, staminaCost);

        dbcData.Stamina = currentStamina - actualCost;
        if (!player.worldObj.isRemote) {
            dbcData.saveNBTData(true);
        }
    }

    private float calculateAdjustedCostPercentage(float constitutionDifference) {
        if (constitutionDifference > 50) {
            return Config.extraStaminaCostPercentage * 2.0f;
        } else if (constitutionDifference < -50) {
            return Config.extraStaminaCostPercentage * 0.5f;
        } else {
            return Config.extraStaminaCostPercentage;
        }
    }

    private void handleEnergyConsumption(EntityPlayer player) {
        if (!Config.enableExtraEnergyCost) return;

        DBCData dbcData = DBCData.get(player);
        int currentEnergy = dbcData.Ki;
        if (currentEnergy <= 0) return;

        int energyCost = Math.max(1, (int) (currentEnergy * Config.extraEnergyCostPercentage));
        int actualEnergyCost = Math.min(currentEnergy, energyCost);

        dbcData.Ki = currentEnergy - actualEnergyCost;
        if (!player.worldObj.isRemote) {
            dbcData.saveNBTData(true);
        }
    }

    private void applyStaminaPenalty(EntityPlayer player, PlayerGravityData data) {
        DBCData dbcData = DBCData.get(player);
        data.penaltyEndTime = System.currentTimeMillis() + PENALTY_DURATION_MS;
        data.isActive = false;
        removeGravityEffect(player);

        NBTTagCompound nbt = JRMCoreH.nbt(player, "pres");
        String statusEffects = dbcData.StatusEffects;
        statusEffects = JRMCoreH.StusEfcts(19, statusEffects, nbt, false);
        statusEffects = JRMCoreH.StusEfcts(13, statusEffects, nbt, false);
        dbcData.StatusEffects = statusEffects;
        if (!player.worldObj.isRemote) {
            dbcData.saveNBTData(true);
        }
    }

    private boolean isInPenaltyState(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        return data.penaltyEndTime > System.currentTimeMillis();
    }

    private void giveReward(EntityPlayer player) {
        DBCData dbcData = DBCData.get(player);
        PlayerGravityData data = getPlayerData(player);

        if (dbcData.Fusion != null && !dbcData.Fusion.isEmpty()) return;
        if (dbcData.Release < 100) return;
        if (dbcData.isKO) return;

        int playerLevel = calculatePlayerLevel(player);
        int reward = (int) (playerLevel * data.gravityMultiplier * Config.gravityRewardMultiplier);

        if (reward > 0) {
            int currentTp = dbcData.TP;
            long potentialTp = (long) currentTp + (long) reward;
            dbcData.TP = (int) Math.min(potentialTp, MAX_TP_CAP);
            if (!player.worldObj.isRemote) {
                dbcData.saveNBTData(true);
            }
        }
    }

    private int calculatePlayerLevel(EntityPlayer player) {
        DBCData dbcData = DBCData.get(player);
        int totalAttributes = dbcData.STR + dbcData.DEX + dbcData.CON +
                dbcData.WIL + dbcData.MND + dbcData.SPI;

        float level = (totalAttributes - ATTRIBUTE_BASELINE) / LEVEL_DIVISOR;
        return Math.max(1, (int) Math.ceil(level));
    }

    public void resetAttackCount(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        data.attackCount = 0;
    }

    public static void incrementAttackIfHasEffect(EntityPlayer player) {
        if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Weight)) {
            AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Weight);
            if (effect instanceof Weight weightEffect) {
                weightEffect.incrementAttackCount(player);
            }
        }
    }

    public static float getPlayerGravity(EntityPlayer player) {
        return JRMCoreH.getFloat(player, "jrmcGravForce");
    }

    public int getAttackCount(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        return data.attackCount;
    }
}
