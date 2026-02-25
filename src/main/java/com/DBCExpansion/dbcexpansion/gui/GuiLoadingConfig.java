package com.DBCExpansion.dbcexpansion.gui;

import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class GuiLoadingConfig extends GuiScreen {
    private UnifiedGuiReward.DragonType dragonType;

    public GuiLoadingConfig(UnifiedGuiReward.DragonType dragonType) {
        this.dragonType = dragonType;
    }

    @Override
    public void initGui() {
        super.initGui();

        UnifiedRewardManager.DragonType unifiedDragonType = convertToUnifiedDragonType(dragonType);

        UnifiedRewardManager.requestServerConfig(unifiedDragonType);

        new Thread(() -> {
            int attempts = 0;
            while (attempts < 50) {
                try {
                    Thread.sleep(500);
                    if (UnifiedRewardManager.isConfigReady(unifiedDragonType)) {
                        Minecraft mc = Minecraft.getMinecraft();
                        mc.displayGuiScreen(new UnifiedGuiReward(dragonType));
                        return;
                    }
                    attempts++;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            Minecraft mc = Minecraft.getMinecraft();
            mc.displayGuiScreen(new UnifiedGuiReward(dragonType));
        }).start();
    }

    private UnifiedRewardManager.DragonType convertToUnifiedDragonType(UnifiedGuiReward.DragonType guiDragonType) {
        switch (guiDragonType) {
            case DAIMA_PORUNGA:
                return UnifiedRewardManager.DragonType.DAIMA_PORUNGA;
            case SHENRON:
                return UnifiedRewardManager.DragonType.SHENRON;
            case BLACK_STAR_SHENRON:
                return UnifiedRewardManager.DragonType.BLACK_STAR_SHENRON;
            case PORUNGA:
                return UnifiedRewardManager.DragonType.PORUNGA;
            default:
                return UnifiedRewardManager.DragonType.DAIMA_PORUNGA; // 默认
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
