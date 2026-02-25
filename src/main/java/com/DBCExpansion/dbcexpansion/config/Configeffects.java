package com.DBCExpansion.dbcexpansion.config;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public class Configeffects {

    private static Configuration config;

    // Hopesword 配置项 - 使用数组
    public static float[] hopeswordConfig;

    public static float[] DimensionSwordConfig;

    public static void init(File dbcexpansionDir) {
        // 直接使用传入的dbcexpansion文件夹路径
        if (!dbcexpansionDir.exists()) {
            dbcexpansionDir.mkdirs();
        }

        // 配置文件路径：config/dbcexpansion/effects.cfg
        File configFile = new File(dbcexpansionDir, "effects.cfg");
        config = new Configuration(configFile);

        // 设置配置文件的分类注释
        config.setCategoryComment("hopesword",
            "Hopesword Effect Settings / 希望之剑效果设置\n" +
                "Configure the Hopesword effect bonuses and costs / 配置希望之剑效果的加成和消耗\n" +
                "Order: Strength, Dexterity, Willpower, KiDrain / 顺序: 力量, 敏捷, 意志力, 气消耗"
        );

        loadConfig();
    }

    public static void loadConfig() {
        try {
            // 使用数组配置 - 四个值按顺序：Strength, Dexterity, Willpower, KiDrain
            double[] doubleConfig = config.get("hopesword",
                "hopeswordConfig",
                new double[]{0.5, 0.5, 0.5, -0.2},
                "Hopesword Configuration / 希望之剑配置\n" +
                    "Format: Strength, Dexterity, Willpower, KiDrain / 格式: 力量, 敏捷, 意志力, 气消耗\n" +
                    "Default: 0.5, 0.5, 0.5, -0.2 / 默认: 0.5, 0.5, 0.5, -0.2"
            ).getDoubleList();

            double[] doubleConfig2 = config.get("DimensionSword",
                "DimensionSwordConfig",
                new double[]{0.5, 0.5, 0.5, -0.2},
                "DimensionSword Configuration / 次元之剑配置\n" +
                    "Format: Strength, Dexterity, Willpower, KiDrain / 格式: 力量, 敏捷, 意志力, 气消耗\n" +
                    "Default: 1.0, 1.0, 1.0, -0.4 / 默认: 1.0, 1.0, 1.0, -0.4"
            ).getDoubleList();

            // 将 double 数组转换为 float 数组
            hopeswordConfig = new float[doubleConfig.length];
            for (int i = 0; i < doubleConfig.length; i++) {
                hopeswordConfig[i] = (float) doubleConfig[i];
            }
            DimensionSwordConfig = new float[doubleConfig2.length];
            for (int i = 0; i < doubleConfig2.length; i++) {
                DimensionSwordConfig[i] = (float) doubleConfig2[i];
            }

            // 确保数组有4个元素
            if (hopeswordConfig.length < 4) {
                float[] defaultConfig = {0.5f, 0.5f, 0.5f, -0.2f};
                float[] newConfig = new float[4];
                for (int i = 0; i < 4; i++) {
                    newConfig[i] = i < hopeswordConfig.length ? hopeswordConfig[i] : defaultConfig[i];
                }
                hopeswordConfig = newConfig;
            }
            if (DimensionSwordConfig.length < 4) {
                float[] defaultConfig = {1.0f, 1.0f, 1.0f, -0.4f};
                float[] newConfig = new float[4];
                for (int i = 0; i < 4; i++) {
                    newConfig[i] = i < DimensionSwordConfig.length ? DimensionSwordConfig[i] : defaultConfig[i];
                }
                DimensionSwordConfig = newConfig;
            }

        } catch (Exception e) {
            System.err.println("Error loading config file / 加载配置文件时出错: " + e.getMessage());
            // 设置默认值
            hopeswordConfig = new float[]{0.5f, 0.5f, 0.5f, -0.2f};
            DimensionSwordConfig = new float[]{1.0f, 1.0f, 1.0f, -0.4f};
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    // 提供便捷的获取方法
    public static float getHopeswordStrengthBonus() {
        return hopeswordConfig[0];
    }
    public static float getHopeswordDexterityBonus() {
        return hopeswordConfig[1];
    }

    public static float getHopeswordWillpowerBonus() {
        return hopeswordConfig[2];
    }

    public static float getHopeswordKiDrain() {
        return hopeswordConfig[3];
    }

    public static float getDimensionSwordStrengthBonus() {
        return DimensionSwordConfig[0];
    }

    public static float getDimensionSwordDexterityBonus() {
        return DimensionSwordConfig[1];
    }

    public static float getDimensionSwordWillpowerBonus() {
        return DimensionSwordConfig[2];
    }

    public static float getDimensionSwordKiDrain() {
        return DimensionSwordConfig[3];
    }

    public static Configuration getConfig() {
        return config;
    }

    public static void reloadConfig() {
        loadConfig();
    }
}
