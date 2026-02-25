package com.DBCExpansion.dbcexpansion.config;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public class Config {

    private static Configuration config;

    // Mixin 配置项 - 只保留 EntityDragonMixin 开关
    public static boolean enableNEWGUI;
    // 重力训练奖励倍数配置
    public static float gravityRewardMultiplier;
    public static int REQUIRED_ATTACKS;
    // 希望之剑能量阈值配置
    public static int HOPESWORD_ENERGY_REQUIRED;
    // 重力倍数计算系数配置
    public static float GRAVITY_CALCULATION_RATIO;

    // 简化耐力消耗系统配置
    public static boolean ENABLE_EXTRA_STAMINA_COST;
    public static float EXTRA_STAMINA_COST_PERCENTAGE;

    // 能量额外消耗配置
    public static boolean ENABLE_EXTRA_ENERGY_COST;
    public static float EXTRA_ENERGY_COST_PERCENTAGE;

    // 耐力惩罚效果配置
    public static boolean ENABLE_STAMINA_PENALTY_EFFECT;

    public static void init(File dbcexpansionDir) {
        // 创建配置文件路径：config/dbcexpansion/main.cfg
        File configFile = new File(dbcexpansionDir, "main.cfg");
        config = new Configuration(configFile);

        // 设置配置文件的分类注释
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

        loadConfig();
    }

    public static void loadConfig() {
        try {
            // EntityDragonMixin 开关 - 修改神龙GUI的Mixin
            enableNEWGUI = config.getBoolean(
                "enableEntityDragonMixin",
                "shenron",
                true,
                "Whether to enable modification of the DBC Shenron GUI / 是否启用对DBC神龙GUI的修改\n" +
                    "If disabled, the original Shenron GUI will be used / 如果禁用，将使用原始的神龙GUI"
            );

            // 重力训练奖励倍数配置 - 使用 getFloat 方法
            gravityRewardMultiplier = config.getFloat(
                "gravityRewardMultiplier",
                "gravity_training",
                0.2f, // 默认值 0.2 (相当于除以2)
                0.01f, // 最小值
                10.0f, // 最大值
                "Gravity training reward multiplier / 重力训练奖励倍数\n" +
                    "Reward calculation: playerLevel * gravityMultiplier * thisValue / 奖励计算：玩家等级 * 重力倍数 * 此配置值\n" +
                    "Default 0.5 means half reward, 1.0 means full reward / 默认0.5表示一半奖励，1.0表示全额奖励"
            );

            // 满足奖励所需的攻击次数配置 - 使用 getInt 方法
            REQUIRED_ATTACKS = config.getInt(
                "requiredAttacks",
                "gravity_training",
                10, // 默认值 10次
                1, // 最小值 (至少1次)
                100, // 最大值 (最多100次)
                "Required number of attacks to receive gravity training reward / 获取重力训练奖励所需的攻击次数\n" +
                    "Player must complete this many attacks to get the reward / 玩家必须完成这么多次攻击才能获得奖励"
            );

            // 希望之剑能量阈值配置 - 使用 getInt 方法
            HOPESWORD_ENERGY_REQUIRED = config.getInt(
                "energyRequired",
                "hopesword",
                100000, // 默认值 100000
                1000, // 最小值 (至少1000能量)
                1000000, // 最大值 (最多100万能量)
                "Energy required to activate Hopesword effect / 激活希望之剑效果所需的能量值\n" +
                    "Player must have at least this much energy to use the Hopesword / 玩家必须拥有至少这么多能量才能使用希望之剑"
            );

            // 重力倍数计算系数配置 - 使用 getFloat 方法
            GRAVITY_CALCULATION_RATIO = config.getFloat(
                "gravityCalculationRatio",
                "gravity_training",
                0.8f, // 默认值 0.8 (80%)
                0.01f, // 最小值 (1%)
                10.0f, // 最大值 (1000%)
                "Gravity calculation ratio from DEX / 根据敏捷计算重力倍数的系数\n" +
                    "Formula: gravityMultiplier = jrmcDexI * thisRatio / 计算公式：重力倍数 = jrmcDexI * 此系数\n" +
                    "Default 0.8 means 80% of DEX value / 默认0.8表示敏捷值的80%"
            );

            // ========== 简化耐力消耗系统配置 ==========

            // 额外耐力消耗开关
            ENABLE_EXTRA_STAMINA_COST = config.getBoolean(
                "enableExtraStaminaCost",
                "stamina_system",
                true,
                "Whether to enable extra stamina consumption for gravity training / 是否开启重力训练的额外耐力消耗\n" +
                    "If enabled, attacks will consume stamina based on configuration / 如果开启，攻击将根据配置消耗耐力"
            );

            // 额外耐力消耗百分比
            EXTRA_STAMINA_COST_PERCENTAGE = config.getFloat(
                "extraStaminaCostPercentage",
                "stamina_system",
                0.10f, // 默认值 10%
                0.01f, // 最小值 (1%)
                1.0f,  // 最大值 (100%)
                "Extra stamina consumption percentage / 额外耐力消耗百分比\n" +
                    "Base stamina consumption percentage for gravity training attacks / 重力训练攻击的基础耐力消耗百分比\n" +
                    "Light consumption: thisValue * 0.5 (50%) / 轻度消耗：此值 * 0.5 (50%)\n" +
                    "Normal consumption: thisValue * 1.0 (100%) / 标准消耗：此值 * 1.0 (100%)\n" +
                    "Heavy consumption: thisValue * 2.0 (200%) / 重度消耗：此值 * 2.0 (200%)"
            );

            // ========== 能量额外消耗配置 ==========

            // 额外能量消耗开关
            ENABLE_EXTRA_ENERGY_COST = config.getBoolean(
                "enableExtraEnergyCost",
                "stamina_system",
                false, // 默认关闭
                "Whether to enable extra energy consumption for gravity training / 是否开启重力训练的额外能量消耗\n" +
                    "If enabled, attacks will consume 5% of current energy / 如果开启，攻击将消耗当前能量的5%"
            );

            // 额外能量消耗百分比
            EXTRA_ENERGY_COST_PERCENTAGE = config.getFloat(
                "extraEnergyCostPercentage",
                "stamina_system",
                0.05f, // 默认值 5%
                0.01f, // 最小值 (1%)
                1.0f,  // 最大值 (100%)
                "Extra energy consumption percentage / 额外能量消耗百分比\n" +
                    "Energy consumption percentage for gravity training attacks / 重力训练攻击的能量消耗百分比\n" +
                    "Default 0.05 means 5% of current energy / 默认0.05表示当前能量的5%"
            );

            // ========== 耐力惩罚效果配置 ==========

            // 耐力惩罚效果开关
            ENABLE_STAMINA_PENALTY_EFFECT = config.getBoolean(
                "enableStaminaPenaltyEffect",
                "stamina_system",
                false, // 默认关闭
                "Whether to enable penalty effect when stamina is too low / 是否在耐力过低时启用惩罚效果\n" +
                    "If enabled, player will get penalty effect and gravity training will be disabled temporarily / 如果开启，玩家将获得惩罚效果并暂时关闭重力训练"
            );

        } catch (Exception e) {
            System.err.println("Error loading config file / 加载配置文件时出错: " + e.getMessage());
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
