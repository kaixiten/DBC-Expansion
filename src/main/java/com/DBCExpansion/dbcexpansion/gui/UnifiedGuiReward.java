package com.DBCExpansion.dbcexpansion.gui;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
import com.DBCExpansion.dbcexpansion.network.RewardExecutionPacket;
import com.DBCExpansion.dbcexpansion.network.RewardExecutionResultPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class UnifiedGuiReward extends GuiScreen {
    public static final int GUI_WIDTH = 180;
    public static final int GUI_HEIGHT = 224;

    private static final Logger logger = Logger.getLogger(UnifiedGuiReward.class.getName());

    public enum DragonType {
        DAIMA_PORUNGA("dbc.wish.new.dragon", "dbc.gui.selectwish", "DaimaWish", 0,
            "dbcexpansion:textures/gui/wish.png", "dbcexpansion:textures/gui/guibutton.png"),
        SHENRON("dbc.wish3.new.dragon", "dbc.gui.selectwish3", "DQWish", 1,
            "dbcexpansion:textures/gui/wish3.png", "dbcexpansion:textures/gui/guibutton3.png"),
        BLACK_STAR_SHENRON("dbc.wish2.new.dragon", "dbc.gui.selectwish2", "GTWish", 2,
            "dbcexpansion:textures/gui/wish2.png", "dbcexpansion:textures/gui/guibutton2.png"),
        PORUNGA("dbc.wish4.new.dragon", "dbc.gui.selectwish4", "NMKWish", 3,
            "dbcexpansion:textures/gui/wish4.png", "dbcexpansion:textures/gui/guibutton.png");

        private final String titleKey;
        private final String wishCountKey;
        private final String nbtKey;
        private final int managerIndex;
        private final String texturePath;
        private final String buttonTexturePath;

        DragonType(String titleKey, String wishCountKey, String nbtKey, int managerIndex,
                   String texturePath, String buttonTexturePath) {
            this.titleKey = titleKey;
            this.wishCountKey = wishCountKey;
            this.nbtKey = nbtKey;
            this.managerIndex = managerIndex;
            this.texturePath = texturePath;
            this.buttonTexturePath = buttonTexturePath;
        }

        public String getTitleKey() { return titleKey; }
        public String getWishCountKey() { return wishCountKey; }
        public String getNbtKey() { return nbtKey; }
        public int getManagerIndex() { return managerIndex; }
        public String getTexturePath() { return texturePath; }
        public String getButtonTexturePath() { return buttonTexturePath; }
    }

    // 按钮ID常量
    private static final int SCROLL_UP_BUTTON_ID = 100;
    private static final int SCROLL_DOWN_BUTTON_ID = 101;

    private final DragonType dragonType;
    private final int xSize = GUI_WIDTH;
    private final int ySize = GUI_HEIGHT;
    private int guiLeft;
    private int guiTop;

    private final List<GuiButton> allButtons = new ArrayList<>();
    private final List<GuiButton> visibleButtons = new ArrayList<>();
    private int scrollOffset = 0;
    private final int maxVisibleButtons = 4;
    private final int buttonHeight = 20;
    private final int buttonSpacing = 10;
    private UnifiedGuiButton scrollUpButton;
    private UnifiedGuiButton scrollDownButton;
    private boolean isScrolling = false;
    private int remainingWishes = 1;

    private List<UnifiedRewardManager.RewardConfig> rewards;
    private boolean configLoaded = false;

    public UnifiedGuiReward(DragonType dragonType) {
        this.dragonType = dragonType;
    }

    @Override
    public void initGui() {
        // 多人模式：异步请求服务端配置（不阻塞），loadGui() 内部使用已有配置
        // 服务器已在玩家登录时预推送全部龙类型配置，此处请求仅作兜底
        if (!Minecraft.getMinecraft().isSingleplayer()) {
            UnifiedRewardManager.DragonType unifiedDragonType = UnifiedRewardManager.DragonType.values()[dragonType.getManagerIndex()];
            UnifiedRewardManager.requestServerConfig(unifiedDragonType);
            // 注意：不等待配置到达，直接 loadGui() 用已有配置登录时预推送的或本地兜底
        }

        loadGui();
    }

    /**
     * 由 ConfigDataPacket.Handler 调用（客户端线程），服务端配置到达后刷新 GUI。
     * 如果 GUI 未打开则不做任何事。
     */
    public void onServerConfigLoaded() {
        if (this.mc == null) return;
        if (this.mc.currentScreen == this) {
            loadGui();
        }
    }

    private void loadGui() {
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;

        UnifiedRewardManager.DragonType unifiedDragonType = UnifiedRewardManager.DragonType.values()[dragonType.getManagerIndex()];
        rewards = UnifiedRewardManager.getRewards(unifiedDragonType);

        if (this.mc == null || this.mc.thePlayer == null) {
            return;
        }

        NBTTagCompound nbt = this.mc.thePlayer.getEntityData();
        String totalWishNbtKey = dragonType.getNbtKey();
        // 注意：resetRewardUses 已移除——服务端负责维护奖励使用次数，GUI 只读不写

        this.remainingWishes = nbt.hasKey(totalWishNbtKey) ? nbt.getInteger(totalWishNbtKey) : 1;
        if (this.remainingWishes <= 0) {
            if (this.mc != null && this.mc.thePlayer != null) {
                this.mc.thePlayer.closeScreen();
            }
            return;
        }

        allButtons.clear();
        visibleButtons.clear();
        this.buttonList.clear();

        for (int i = 0; i < rewards.size(); i++) {
            UnifiedRewardManager.RewardConfig reward = rewards.get(i);
            int remainingUses = UnifiedRewardManager.getInstance(unifiedDragonType).getRemainingUses(this.mc.thePlayer, i, reward);
            String buttonText = remainingUses > 0 ? reward.displayName + " (" + remainingUses + "/" + reward.maxUses + ")" : reward.displayName + " (0/" + reward.maxUses + ")";
            int textWidth = this.fontRendererObj.getStringWidth(buttonText);
            int buttonWidth = Math.min(Math.max(textWidth + 40, 120), 140);
            UnifiedGuiButton button = new UnifiedGuiButton(i, 0, 0, buttonWidth, buttonHeight, buttonText, dragonType.getButtonTexturePath());
            button.enabled = remainingUses > 0;
            allButtons.add(button);
        }

        scrollUpButton = new UnifiedGuiButton(SCROLL_UP_BUTTON_ID, guiLeft + xSize - 20 + 30, guiTop + 40 - 20, 16, 16, "↑", dragonType.getButtonTexturePath());
        scrollDownButton = new UnifiedGuiButton(SCROLL_DOWN_BUTTON_ID, guiLeft + xSize - 20 + 30, guiTop + ySize - 25 - 20, 16, 16, "↓", dragonType.getButtonTexturePath());

        this.buttonList.add(scrollUpButton);
        this.buttonList.add(scrollDownButton);

        this.scrollOffset = 0;
        updateVisibleButtons();
        configLoaded = true;
    }

    private void updateVisibleButtons() {
        visibleButtons.clear();

        this.buttonList.removeIf(button -> button != null && button.id < 100);

        this.buttonList.add(scrollUpButton);
        this.buttonList.add(scrollDownButton);

        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, allButtons.size() - maxVisibleButtons)));

        int startIndex = scrollOffset;
        int endIndex = Math.min(scrollOffset + maxVisibleButtons, allButtons.size());

        for (int i = startIndex; i < endIndex; i++) {
            UnifiedGuiButton button = (UnifiedGuiButton) allButtons.get(i);
            if (button != null) {
                int yPos = guiTop + 40 + (i - startIndex) * (buttonHeight + buttonSpacing) + 20;
                button.xPosition = guiLeft + (xSize - button.width) / 2;
                button.yPosition = yPos;
                visibleButtons.add(button);
                this.buttonList.add(button);
            }
        }

        if (scrollUpButton != null) {
            scrollUpButton.xPosition = guiLeft + xSize - 20 + 30;
            scrollUpButton.yPosition = guiTop + 40 - 20;
            scrollUpButton.enabled = scrollOffset > 0;
        }
        if (scrollDownButton != null) {
            scrollDownButton.xPosition = guiLeft + xSize - 20 + 30;
            scrollDownButton.yPosition = guiTop + ySize - 25 - 20;
            scrollDownButton.enabled = scrollOffset + maxVisibleButtons < allButtons.size();
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null || !configLoaded) return;

        if (button.id >= 0 && button.id < allButtons.size()) {
            if (this.remainingWishes <= 0) {
                if (this.mc != null && this.mc.thePlayer != null) {
                    this.mc.thePlayer.closeScreen();
                }
                return;
            }

            UnifiedRewardManager.DragonType unifiedDragonType = UnifiedRewardManager.DragonType.values()[dragonType.getManagerIndex()];
            UnifiedRewardManager.RewardConfig reward = rewards.get(button.id);
            int remainingUses = UnifiedRewardManager.getInstance(unifiedDragonType).getRemainingUses(this.mc.thePlayer, button.id, reward);

            if (remainingUses <= 0) {
                if (this.mc != null && this.mc.thePlayer != null) {
                    this.mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText("This wish has reached its usage limit!"));
                }
                return;
            }

            if (this.remainingWishes < reward.usesPerWish) {
                if (this.mc != null && this.mc.thePlayer != null) {
                    this.mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText("Not enough wishes for this reward!"));
                }
                return;
            }

            // 发送奖励执行请求到服务器，由服务端验证、记录、执行
            DBCExpansion.network.sendToServer(
                new RewardExecutionPacket(unifiedDragonType.getManagerIndex(), button.id));

            // 发送后立即关闭 GUI — 等待服务端结果包更新显示
            // 注意：不再在客户端修改 NBT，所有状态管理由服务端完成
            if (this.mc != null && this.mc.thePlayer != null) {
                this.mc.thePlayer.closeScreen();
            }
        } else if (button.id == SCROLL_UP_BUTTON_ID) {
            scrollOffset = Math.max(0, scrollOffset - 1);
            updateVisibleButtons();
        } else if (button.id == SCROLL_DOWN_BUTTON_ID) {
            scrollOffset = Math.min(Math.max(0, allButtons.size() - maxVisibleButtons), scrollOffset + 1);
            updateVisibleButtons();
        }
    }

    /**
     * 由 RewardExecutionResultPacket.Handler 调用，在客户端线程上执行。
     * 根据服务端返回的结果更新 GUI 显示。
     */
    public void onRewardResult(RewardExecutionResultPacket result) {
        if (this.mc == null || this.mc.thePlayer == null) return;

        // 同步服务端返回的许愿次数到本地 NBT（用于下次打开 GUI 时读取）
        NBTTagCompound nbt = this.mc.thePlayer.getEntityData();
        String totalWishNbtKey = dragonType.getNbtKey();
        nbt.setInteger(totalWishNbtKey, result.remainingWishes);

        if (result.success) {
            this.mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                "§aReward granted successfully! 许愿次数: " + result.remainingWishes));
        } else {
            this.mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                "§cFailed to grant reward!"));
        }

        // 如果 GUI 仍打开，重新加载以更新按钮状态
        if (this.mc.currentScreen == this) {
            loadGui();
        }
    }

    private void updateButtonState(int buttonId) {
        if (buttonId < 0 || buttonId >= allButtons.size()) return;

        UnifiedGuiButton button = (UnifiedGuiButton) allButtons.get(buttonId);
        if (button == null) return;

        UnifiedRewardManager.DragonType unifiedDragonType = UnifiedRewardManager.DragonType.values()[dragonType.getManagerIndex()];
        UnifiedRewardManager.RewardConfig reward = rewards.get(buttonId);
        int remainingUses = UnifiedRewardManager.getInstance(unifiedDragonType).getRemainingUses(this.mc.thePlayer, buttonId, reward);

        String newText = remainingUses > 0 ? reward.displayName + " (" + remainingUses + "/" + reward.maxUses + ")" : reward.displayName + " (0/" + reward.maxUses + ")";
        button.displayString = newText;
        button.enabled = remainingUses > 0;

        for (int i = 0; i < visibleButtons.size(); i++) {
            if (visibleButtons.get(i).id == buttonId) {
                visibleButtons.get(i).displayString = newText;
                visibleButtons.get(i).enabled = button.enabled;
                break;
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ResourceLocation background = new ResourceLocation(dragonType.getTexturePath());
        this.mc.getTextureManager().bindTexture(background);
        drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        this.fontRendererObj.drawString(I18n.format(dragonType.getTitleKey()), this.guiLeft + 5, this.guiTop + 5, 0x404040);
        this.fontRendererObj.drawString(I18n.format(dragonType.getWishCountKey()) + this.remainingWishes, this.guiLeft + 5, this.guiTop + 14, 0x404040);
        int scrollBarTop = guiTop + 56 - 15;
        int scrollBarBottom = guiTop + ySize - 40 - 15;
        drawRect(guiLeft + xSize - 18 + 30, scrollBarTop, guiLeft + xSize - 6 + 30, scrollBarBottom, 0xFF888888);

        if (allButtons.size() > maxVisibleButtons) {
            int scrollBarHeight = scrollBarBottom - scrollBarTop;
            int scrollSliderHeight = Math.max(20, scrollBarHeight * maxVisibleButtons / allButtons.size());
            int scrollSliderY = scrollBarTop + (scrollBarHeight - scrollSliderHeight) * scrollOffset / Math.max(1, (allButtons.size() - maxVisibleButtons));
            drawRect(guiLeft + xSize - 18 + 30, scrollSliderY, guiLeft + xSize - 6 + 30, scrollSliderY + scrollSliderHeight, 0xFF444444);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!configLoaded) return;

        try {
            super.mouseClicked(mouseX, mouseY, mouseButton);
        } catch (Exception e) {
            e.printStackTrace();
        }

        int scrollBarLeft = guiLeft + xSize - 18 + 30;
        int scrollBarRight = guiLeft + xSize - 6 + 30;
        int scrollBarTop = guiTop + 56 - 15;
        int scrollBarBottom = guiTop + ySize - 40 - 15;

        if (mouseX >= scrollBarLeft && mouseX <= scrollBarRight &&
            mouseY >= scrollBarTop && mouseY <= scrollBarBottom) {
            isScrolling = true;
            handleScrollbarClick(mouseY);
        }
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        if (!configLoaded) return;

        try {
            super.mouseMovedOrUp(mouseX, mouseY, state);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (state == 0 || state == 1) {
            isScrolling = false;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int lastButtonClicked, long timeSinceMouseClick) {
        if (!configLoaded) return;

        try {
            super.mouseClickMove(mouseX, mouseY, lastButtonClicked, timeSinceMouseClick);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (isScrolling) {
            handleScrollbarClick(mouseY);
        }
    }

    private void handleScrollbarClick(int mouseY) {
        int scrollBarTop = guiTop + 56 - 15;
        int scrollBarBottom = guiTop + ySize - 40 - 15;
        int scrollBarHeight = scrollBarBottom - scrollBarTop;

        float relativePosition = (float)(mouseY - scrollBarTop) / scrollBarHeight;
        relativePosition = Math.max(0, Math.min(1, relativePosition));

        scrollOffset = (int)(relativePosition * Math.max(0, (allButtons.size() - maxVisibleButtons)));
        updateVisibleButtons();
    }

    @Override
    public void handleMouseInput() {
        if (!configLoaded) return;

        super.handleMouseInput();

        int mouseWheelDelta = Mouse.getEventDWheel();

        if (mouseWheelDelta != 0) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;

            if (isMouseInGuiArea(mouseX, mouseY)) {
                if (mouseWheelDelta > 0) {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                } else {
                    scrollOffset = Math.min(Math.max(0, allButtons.size() - maxVisibleButtons), scrollOffset + 1);
                }
                updateVisibleButtons();
            }
        }
    }

    private boolean isMouseInGuiArea(int mouseX, int mouseY) {
        return mouseX >= guiLeft && mouseX <= guiLeft + xSize &&
            mouseY >= guiTop && mouseY <= guiTop + ySize;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
