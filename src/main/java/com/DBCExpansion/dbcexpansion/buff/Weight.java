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

    private static final Map<UUID, PlayerGravityData> playerDataMap = new ConcurrentHashMap<>();

    private static class PlayerGravityData {
        int attackCount = 0;
        boolean isActive = false;
        float gravityMultiplier = 1.0f;
        int lastDexValue = 0;
        long penaltyEndTime = 0;
    }

    public Weight(){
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
        int dexValue = JRMCoreH.getInt(player, "jrmcDexI");
        PlayerGravityData data = getPlayerData(player);
        data.lastDexValue = dexValue;

        float gravityFromDex = dexValue * Config.GRAVITY_CALCULATION_RATIO;
        data.gravityMultiplier = (int) gravityFromDex;

        if (data.gravityMultiplier < 1.0f) {
            data.gravityMultiplier = 1.0f;
        }
    }

    public boolean isActive(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (isInPenaltyState(player)) {
            return false;
        }
        return data.isActive;
    }

    @Override
    public void onAdded(EntityPlayer player, PlayerEffect playerEffect) {
        PlayerDBCInfo c = PlayerDataUtil.getDBCInfo(player);
        c.updateClient();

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
        DBCData dbcData = DBCData.get(player);

        PlayerGravityData data = getPlayerData(player);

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
        JRMCoreH.setFloat(1.0f, player, "jrmcGravForce");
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

        return currentGravity != 1.0f && lastGravTime > currentTime;
    }

    private void updateGravityIfDexChanged(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) return;

        int currentDex = JRMCoreH.getInt(player, "jrmcDexI");

        if (currentDex != data.lastDexValue) {
            float expectedGravity = (int)(currentDex * 0.8f);
            expectedGravity = Math.max(1.0f, expectedGravity);

            if (expectedGravity != data.gravityMultiplier) {
                data.gravityMultiplier = expectedGravity;
                data.lastDexValue = currentDex;
                applyGravityEffect(player);
            }
        }
    }

    private int getCurrentEpoch() {
        return (int)(System.currentTimeMillis() / 1000L);
    }

    public void incrementAttackCount(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        if (!data.isActive) {
            return;
        }

        if (Config.ENABLE_EXTRA_STAMINA_COST) {
            int currentStamina = JRMCoreH.getInt(player, "jrmcStamina");
            int constitution = JRMCoreH.getInt(player, "jrmcCnsI");
            float minStaminaThreshold = constitution * 3.5f * 0.01f;

            if (currentStamina <= minStaminaThreshold) {
                if (Config.ENABLE_STAMINA_PENALTY_EFFECT) {
                    applyStaminaPenalty(player, data);
                }
                return;
            }
            float staminaConstitutionValue = currentStamina / 3.5f;
            float constitutionDifference = staminaConstitutionValue - constitution;
            float adjustedCostPercentage;

            if (constitutionDifference > 50) {
                adjustedCostPercentage = Config.EXTRA_STAMINA_COST_PERCENTAGE * 2.0f;
            } else if (constitutionDifference < -50) {
                adjustedCostPercentage = Config.EXTRA_STAMINA_COST_PERCENTAGE * 0.5f;
            } else {
                adjustedCostPercentage = Config.EXTRA_STAMINA_COST_PERCENTAGE;
            }

            int staminaCost = Math.max(1, (int)(currentStamina * adjustedCostPercentage));
            int actualCost = Math.min(currentStamina, staminaCost);
            int newStamina = currentStamina - actualCost;
            JRMCoreH.setInt(newStamina, player, "jrmcStamina");
        }

        if (Config.ENABLE_EXTRA_ENERGY_COST) {
            int currentEnergy = JRMCoreH.getInt(player, "jrmcEnrgy");
            if (currentEnergy > 0) {
                int energyCost = Math.max(1, (int)(currentEnergy * Config.EXTRA_ENERGY_COST_PERCENTAGE));
                int actualEnergyCost = Math.min(currentEnergy, energyCost);
                int newEnergy = currentEnergy - actualEnergyCost;
                JRMCoreH.setInt(newEnergy, player, "jrmcEnrgy");
            }
        }

        data.attackCount++;
        if (data.attackCount >= Config.REQUIRED_ATTACKS) {
            giveReward(player);
            data.attackCount = 0;
        }
    }

    private void applyStaminaPenalty(EntityPlayer player, PlayerGravityData data) {
        data.penaltyEndTime = System.currentTimeMillis() + 1000;
        data.isActive = false;
        removeGravityEffect(player);
        NBTTagCompound nbt = JRMCoreH.nbt(player, "pres");
        String StE = nbt.getString("jrmcStatusEff");
        StE = JRMCoreH.StusEfcts(19, StE, nbt, false);
        JRMCoreH.StusEfcts(13, StE, nbt, false);
    }

    private boolean isInPenaltyState(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        return data.penaltyEndTime > System.currentTimeMillis();
    }

    private void giveReward(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        int playerLevel = calculatePlayerLevel(player);
        int reward = (int) (playerLevel * data.gravityMultiplier * Config.gravityRewardMultiplier);

        if (reward > 0) {
            int currentTp = JRMCoreH.getInt(player, "jrmcTpint");
            long potentialTp = (long) currentTp + (long) reward;
            int newTp;

            if (potentialTp > 2000000000) {
                newTp = 2000000000;
            } else {
                newTp = (int) potentialTp;
            }
            JRMCoreH.setInt(newTp, player, "jrmcTpint");
        }
    }

    private int calculatePlayerLevel(EntityPlayer player) {
        int str = JRMCoreH.getInt(player, "jrmcStrI");
        int dex = JRMCoreH.getInt(player, "jrmcDexI");
        int con = JRMCoreH.getInt(player, "jrmcCnsI");
        int wil = JRMCoreH.getInt(player, "jrmcWilI");
        int mnd = JRMCoreH.getInt(player, "jrmcIntI");
        int spi = JRMCoreH.getInt(player, "jrmcCncI");

        int totalAttributes = str + dex + con + wil + mnd + spi;
        float level = (totalAttributes - 60) / 5.0f;

        return Math.max(1, (int) Math.ceil(level));
    }

    public void resetAttackCount(EntityPlayer player) {
        PlayerGravityData data = getPlayerData(player);
        data.attackCount = 0;
    }

    public static void incrementAttackIfHasEffect(EntityPlayer player) {
        if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Weight)) {
            AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Weight);
            if (effect instanceof Weight) {
                Weight weightEffect = (Weight) effect;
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
