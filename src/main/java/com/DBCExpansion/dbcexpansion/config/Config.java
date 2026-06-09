package com.DBCExpansion.dbcexpansion.config;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public class Config {

    private static Configuration config;

    // ========== 神龙 GUI ==========
    public static boolean enableNewGui;

    // ========== 重力训练 ==========
    public static float gravityRewardMultiplier;
    public static int requiredAttacks;
    public static float gravityCalculationRatio;

    // ========== 希望之剑 ==========
    public static int hopeswordEnergyRequired;

    // ========== 耐力系统 ==========
    public static boolean enableExtraStaminaCost;
    public static float extraStaminaCostPercentage;
    public static boolean enableExtraEnergyCost;
    public static float extraEnergyCostPercentage;
    public static boolean enableStaminaPenaltyEffect;

    // ========== 维度之剑 ==========
    public static float dimensionSwordKiDrainPerSecond;   // 每秒 Ki 债务积累量
    public static float dimensionSwordMaxOverloadMultiplier; // 最大过载倍率
    public static float dimensionSwordDebtPenaltyFactor;     // 债务惩罚系数
    public static boolean dimensionSwordDeathEnabled;        // 是否启用死亡惩罚

    public static void init(File dbcexpansionDir) {
        File configFile = new File(dbcexpansionDir, "main.cfg");
        config = new Configuration(configFile);

        // 设置分类注释
        config.setCategoryComment("shenron",
            "Shenron GUI Settings / 神龙GUI设置\n" +
            "Configure Shenron wish interface modifications / 配置神龙许愿界面的修改"
        );

        config.setCategoryComment("gravity_training",
            "Gravity Training Reward Settings / 重力训练奖励设置\n" +
            "Configure gravity training reward calculations / 配置重力训练奖励计算"
        );

        config.setCategoryComment("hopesword",
            "Hopesword Settings / 希望之剑设置\n" +
            "Configure Hopesword energy requirements / 配置希望之剑的能量需求"
        );

        config.setCategoryComment("stamina_system",
            "Stamina Consumption System / 耐力消耗系统\n" +
            "Configure stamina consumption for gravity training / 配置重力训练的耐力消耗"
        );

        config.setCategoryComment("dimension_sword",
            "Dimension Sword Settings / 维度之剑设置\n" +
            "Configure Dimension Sword effect parameters / 配置维度之剑效果的参数"
        );

        loadConfig();
    }

    public static void loadConfig() {
        try {
            // ---------- 神龙 GUI ----------
            enableNewGui = config.getBoolean(
                "enableEntityDragonMixin",
                "shenron",
                true,
                "Whether to enable modification of the DBC Shenron GUI / 是否启用对DBC神龙GUI的修改\n" +
                "If disabled, the original Shenron GUI will be used / 如果禁用，将使用原始的神龙GUI"
            );

            // ---------- 重力训练 ----------
            gravityRewardMultiplier = config.getFloat(
                "gravityRewardMultiplier",
                "gravity_training",
                0.2f, 0.01f, 10.0f,
                "Gravity training reward multiplier / 重力训练奖励倍数\n" +
                "Reward calculation: playerLevel * gravityMultiplier * thisValue / 奖励计算：玩家等级 * 重力倍数 * 此配置值"
            );

            requiredAttacks = config.getInt(
                "requiredAttacks",
                "gravity_training",
                10, 1, 100,
                "Required number of attacks to receive gravity training reward / 获取重力训练奖励所需的攻击次数"
            );

            gravityCalculationRatio = config.getFloat(
                "gravityCalculationRatio",
                "gravity_training",
                0.8f, 0.01f, 10.0f,
                "Gravity calculation ratio from DEX / 根据敏捷计算重力倍数的系数\n" +
                "Formula: gravityMultiplier = jrmcDexI * thisRatio"
            );

            // ---------- 希望之剑 ----------
            hopeswordEnergyRequired = config.getInt(
                "energyRequired",
                "hopesword",
                100000, 1000, 1000000,
                "Energy required to activate Hopesword effect / 激活希望之剑效果所需的能量值"
            );

            // ---------- 耐力系统 ----------
            enableExtraStaminaCost = config.getBoolean(
                "enableExtraStaminaCost",
                "stamina_system",
                true,
                "Whether to enable extra stamina consumption for gravity training / 是否开启重力训练的额外耐力消耗"
            );

            extraStaminaCostPercentage = config.getFloat(
                "extraStaminaCostPercentage",
                "stamina_system",
                0.10f, 0.01f, 1.0f,
                "Extra stamina consumption percentage / 额外耐力消耗百分比"
            );

            enableExtraEnergyCost = config.getBoolean(
                "enableExtraEnergyCost",
                "stamina_system",
                false,
                "Whether to enable extra energy consumption for gravity training / 是否开启重力训练的额外能量消耗"
            );

            extraEnergyCostPercentage = config.getFloat(
                "extraEnergyCostPercentage",
                "stamina_system",
                0.05f, 0.01f, 1.0f,
                "Extra energy consumption percentage / 额外能量消耗百分比"
            );

            enableStaminaPenaltyEffect = config.getBoolean(
                "enableStaminaPenaltyEffect",
                "stamina_system",
                false,
                "Whether to enable penalty effect when stamina is too low / 是否在耐力过低时启用惩罚效果"
            );

            // ---------- 维度之剑 ----------
            dimensionSwordKiDrainPerSecond = config.getFloat(
                "kiDrainPerSecond",
                "dimension_sword",
                1.0f, 0.1f, 10.0f,
                "Ki debt accumulated per second while Dimension Sword is active / 维度之剑激活时每秒积累的 Ki 债务百分比\n" +
                "Default 1.0 means 1% per second (reaches 100% in 100 seconds) / 默认1.0表示每秒1%（100秒达到100%）"
            );

            dimensionSwordMaxOverloadMultiplier = config.getFloat(
                "maxOverloadMultiplier",
                "dimension_sword",
                3.0f, 1.0f, 10.0f,
                "Maximum bonus multiplier when Ki debt reaches 100% / Ki 债务达到100%时的最大属性加成倍率\n" +
                "Final bonus = base bonus * (1 + (kiDebt/100) * (thisValue - 1))"
            );

            dimensionSwordDebtPenaltyFactor = config.getFloat(
                "debtPenaltyFactor",
                "dimension_sword",
                1.2f, 0.5f, 5.0f,
                "Penalty factor applied to accumulated debt when effect ends / 效果结束时对积累债务的惩罚系数\n" +
                "Actual deduction percentage = debt * thisValue"
            );

            dimensionSwordDeathEnabled = config.getBoolean(
                "deathEnabled",
                "dimension_sword",
                true,
                "Whether exceeding debt threshold kills the player / 债务超过阈值时是否杀死玩家"
            );

        } catch (Exception e) {
            System.err.println("Error loading config file: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static Configuration getConfig() {
        return config;
    }

    public static void reloadConfig() {
        loadConfig();
    }
}
