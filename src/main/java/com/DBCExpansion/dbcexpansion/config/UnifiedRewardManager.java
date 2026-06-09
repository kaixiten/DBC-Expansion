package com.DBCExpansion.dbcexpansion.config;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.network.ConfigDataPacket;
import com.DBCExpansion.dbcexpansion.network.JRMCorePacket;
import com.DBCExpansion.dbcexpansion.network.ConfigRequestPacket;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UnifiedRewardManager {

    private static final Logger LOGGER = LogManager.getLogger("DBCExpansion");

    private static final TypeAdapter<RewardConfig> REWARD_CONFIG_TYPE_ADAPTER = new TypeAdapter<RewardConfig>() {
        private final Gson gson = new Gson();

        @Override
        public void write(JsonWriter out, RewardConfig value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }

            out.beginObject();
            out.name("displayName").value(value.displayName);
            out.name("rewardType").value(value.rewardType);
            out.name("rewardValue").value(value.rewardValue);
            out.name("maxUses").value(value.maxUses);
            out.name("usesPerWish").value(value.usesPerWish);

            if ("COMMAND".equalsIgnoreCase(value.rewardType) && value.rewardCommands != null && !value.rewardCommands.isEmpty()) {
                out.name("rewardCommands");
                gson.toJson(value.rewardCommands, List.class, out);
            }
            out.endObject();
        }

        @Override
        public RewardConfig read(JsonReader in) throws IOException {
            RewardConfig config = new RewardConfig();
            in.beginObject();
            while (in.hasNext()) {
                String name = in.nextName();
                switch (name) {
                    case "displayName":
                        config.displayName = in.nextString();
                        break;
                    case "rewardType":
                        config.rewardType = in.nextString();
                        break;
                    case "rewardValue":
                        config.rewardValue = in.nextString();
                        break;
                    case "rewardCommands":
                        config.rewardCommands = gson.fromJson(in, List.class);
                        break;
                    case "maxUses":
                        config.maxUses = in.nextInt();
                        break;
                    case "usesPerWish":
                        config.usesPerWish = in.nextInt();
                        break;
                    default:
                        in.skipValue();
                }
            }
            in.endObject();
            if (config.rewardCommands == null) {
                config.rewardCommands = new ArrayList<>();
            }
            if (!"COMMAND".equalsIgnoreCase(config.rewardType) && config.rewardCommands.isEmpty() && config.rewardValue != null && !config.rewardValue.isEmpty()) {
                config.rewardCommands.add(config.rewardValue);
            }
            return config;
        }
    };

    public static class RewardConfig {
        public String displayName;
        public String rewardType;
        public String rewardValue;
        public List<String> rewardCommands;
        public int maxUses;
        public int usesPerWish;

        public RewardConfig() {
            this.rewardCommands = new ArrayList<>();
            this.maxUses = 1;
            this.usesPerWish = 1;
        }

        public RewardConfig(String displayName, String rewardType, String rewardValue) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = rewardValue != null ? rewardValue : "";
            this.rewardCommands = new ArrayList<>();
            if (rewardValue != null && !rewardValue.isEmpty()) {
                this.rewardCommands.add(rewardValue);
            }
            this.maxUses = 1;
            this.usesPerWish = 1;
        }

        public RewardConfig(String displayName, String rewardType, List<String> rewardCommands) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = "";
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
            this.maxUses = 1;
            this.usesPerWish = 1;
        }

        public RewardConfig(String displayName, String rewardType, String rewardValue, int maxUses, int usesPerWish) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = rewardValue != null ? rewardValue : "";
            this.rewardCommands = new ArrayList<>();
            if (rewardValue != null && !rewardValue.isEmpty()) {
                this.rewardCommands.add(rewardValue);
            }
            this.maxUses = maxUses > 0 ? maxUses : 1;
            this.usesPerWish = usesPerWish > 0 ? usesPerWish : 1;
        }

        public RewardConfig(String displayName, String rewardType, List<String> rewardCommands, int maxUses, int usesPerWish) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = "";
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
            this.maxUses = maxUses > 0 ? maxUses : 1;
            this.usesPerWish = usesPerWish > 0 ? usesPerWish : 1;
        }

        public List<String> getAllCommands() {
            if (rewardCommands != null && !rewardCommands.isEmpty()) {
                return rewardCommands;
            } else if (rewardValue != null && !rewardValue.isEmpty()) {
                List<String> singleCommand = new ArrayList<>();
                singleCommand.add(rewardValue);
                return singleCommand;
            } else {
                return new ArrayList<>();
            }
        }
    }

    public enum DragonType {
        DAIMA_PORUNGA("DaimaPorunga", "config/dbcexpansion/DaimaPorunga.json", "DaimaWish", 0, "dbcexpansion:textures/gui/guibutton.png"),
        SHENRON("Shenron", "config/dbcexpansion/Shenron.json", "DQWish", 1, "dbcexpansion:textures/gui/guibutton3.png"),
        BLACK_STAR_SHENRON("BlackStarShenron", "config/dbcexpansion/BlackStarShenron.json", "GTWish", 2, "dbcexpansion:textures/gui/guibutton2.png"),
        PORUNGA("Porunga", "config/dbcexpansion/Porunga.json", "NMKWish", 3, "dbcexpansion:textures/gui/guibutton.png");

        private final String name;
        private final String configPath;
        private final String nbtKey;
        private final int managerIndex;
        private final String buttonTexture;

        DragonType(String name, String configPath, String nbtKey, int managerIndex, String buttonTexture) {
            this.name = name;
            this.configPath = configPath;
            this.nbtKey = nbtKey;
            this.managerIndex = managerIndex;
            this.buttonTexture = buttonTexture;
        }

        public String getName() { return name; }
        public String getConfigPath() { return configPath; }
        public String getNbtKey() { return nbtKey; }
        public int getManagerIndex() { return managerIndex; }
        public String getButtonTexture() { return buttonTexture; }
    }

    private static final Map<DragonType, UnifiedRewardManager> instances = new ConcurrentHashMap<>();

    private final DragonType dragonType;
    private List<RewardConfig> rewards = new ArrayList<>();
    private List<RewardConfig> clientRewards = new ArrayList<>();
    private final Gson gson = new GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(RewardConfig.class, REWARD_CONFIG_TYPE_ADAPTER)
        .create();
    private boolean initialized = false;
    private boolean clientConfigLoaded = false;

    private UnifiedRewardManager(DragonType dragonType) {
        this.dragonType = dragonType;
    }

    public static UnifiedRewardManager getInstance(DragonType dragonType) {
        return instances.computeIfAbsent(dragonType, UnifiedRewardManager::new);
    }

    public void init() {
        if (initialized) return;
        loadRewardsFromFile();
        initialized = true;
    }

    public void loadRewardsFromFile() {
        File configFile = new File(dragonType.getConfigPath());
        if (configFile.exists()) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(configFile), java.nio.charset.StandardCharsets.UTF_8)) {
                Type listType = new TypeToken<List<RewardConfig>>(){}.getType();
                List<RewardConfig> loadedRewards = gson.fromJson(reader, listType);
                if (loadedRewards != null && !loadedRewards.isEmpty()) {
                    rewards.clear();
                    rewards.addAll(loadedRewards);
                    processRewardConfigs(rewards);
                } else {
                    loadDefaultRewards();
                    saveRewardsToFile();
                }
            } catch (Exception e) {
                loadDefaultRewards();
                saveRewardsToFile();
            }
        } else {
            loadDefaultRewards();
            saveRewardsToFile();
        }
    }

    private void processRewardConfigs(List<RewardConfig> rewardList) {
        for (RewardConfig reward : rewardList) {
            if (reward.rewardCommands == null) {
                reward.rewardCommands = new ArrayList<>();
            }
            if (reward.rewardCommands.size() > 1) {
                reward.rewardValue = "";
            }
            else if (reward.rewardCommands.isEmpty() && reward.rewardValue != null && !reward.rewardValue.isEmpty()) {
                reward.rewardCommands.add(reward.rewardValue);
            }
            // 设置默认值
            if (reward.maxUses <= 0) reward.maxUses = 1;
            if (reward.usesPerWish <= 0) reward.usesPerWish = 1;
        }
    }

    private void loadDefaultRewards() {
        rewards.clear();

        rewards.add(new RewardConfig("Diamond x16", "ITEM", "minecraft:diamond,16", 3, 1));
        rewards.add(new RewardConfig("Tech Chip Tier 3 x2", "ITEM", "jinryuudragonblockc:ItemChipTier3,2", 2, 1));
        rewards.add(new RewardConfig("Potara Earring x1", "ITEM", "npcdbc:potara,1", 1, 1));
        rewards.add(new RewardConfig("Fruit of Might x1", "ITEM", "jinryuudragonblockc:item.fruitofmight,1", 1, 1));
        rewards.add(new RewardConfig("Big Dino Meat x8", "ITEM", "jinryuudragonblockc:ItemDinoMeatCookedBig,8", 5, 1));
        rewards.add(new RewardConfig("Senzu Bean x3", "ITEM", "jinryuudragonblockc:ItemSenzu,3", 10, 1));
        rewards.add(new RewardConfig("Katehin Shard x5", "ITEM", "jinryuudragonblockc:ItemKatchin,5", 3, 1));
        rewards.add(new RewardConfig("Brave Sword x1", "ITEM", "dbcexpansion:brave_sword,1", 1, 1));

        List<String> expCommands = new ArrayList<>();
        expCommands.add("xp 1000 @p");
        expCommands.add("xp 2000 @p");
        rewards.add(new RewardConfig("Multiple Experience", "COMMAND", expCommands, 5, 1));

        List<String> healCommand = new ArrayList<>();
        healCommand.add("jrmcheal all 2100000000 @p");
        rewards.add(new RewardConfig("Restore Health", "COMMAND", healCommand, 3, 1));

        rewards.add(new RewardConfig("I want to be a Child", "DBC_SET_FLOAT", "JRYCAge,25", 1, 1));
        rewards.add(new RewardConfig("I want to be a Young", "DBC_SET_FLOAT", "JRYCAge,90", 1, 1));
        rewards.add(new RewardConfig("I want to be a Old", "DBC_SET_FLOAT", "JRYCAge,300", 1, 1));

        LOGGER.info("已加载{}默认 {} 个奖励", dragonType.getName(), rewards.size());
    }

    private void saveRewardsToFile() {
        try {
            File configDir = new File("config/dbcexpansion");
            if (!configDir.exists()) {
                configDir.mkdirs();
            }
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(dragonType.getConfigPath()), java.nio.charset.StandardCharsets.UTF_8)) {
                gson.toJson(rewards, writer);
            }
        } catch (Exception e) {
            LOGGER.error("保存{}配置失败: {}", dragonType.getName(), e.getMessage(), e);
        }
    }

    public void setClientConfig(List<ConfigDataPacket.RewardData> rewardDataList) {
        try {
            clientRewards.clear();
            if (rewardDataList != null) {
                for (ConfigDataPacket.RewardData data : rewardDataList) {
                    if (data != null) {
                        if ("COMMAND".equals(data.rewardType) && data.rewardCommands != null && !data.rewardCommands.isEmpty()) {
                            clientRewards.add(new RewardConfig(data.displayName, data.rewardType, data.rewardCommands, data.maxUses, data.usesPerWish));
                        } else {
                            clientRewards.add(new RewardConfig(data.displayName, data.rewardType, data.rewardValue, data.maxUses, data.usesPerWish));
                        }
                    }
                }
            }
            clientConfigLoaded = true;
            LOGGER.info("已从服务器加载{}配置，奖励数量: {}", dragonType.getName(), clientRewards.size());
        } catch (Exception e) {
            LOGGER.error("设置客户端配置失败", e);
        }
    }

    public List<RewardConfig> getRewards() {
        // 在多人游戏中，如果已经加载了服务器配置，始终使用服务器配置
        if (Minecraft.getMinecraft().theWorld != null &&
            !Minecraft.getMinecraft().isSingleplayer() &&
            clientConfigLoaded) {
            return clientRewards;
        }

        // 在单人游戏中或未加载服务器配置时使用本地配置
        if (!initialized) {
            init();
        }
        return rewards;
    }

    // 请求服务器配置
    public void requestServerConfig() {
        if (Minecraft.getMinecraft().theWorld != null && !Minecraft.getMinecraft().isSingleplayer()) {
            // 发送配置请求到服务器
            DBCExpansion.network.sendToServer(new ConfigRequestPacket(dragonType.getManagerIndex()));
            LOGGER.info("已请求{}服务器配置", dragonType.getName());
        }
    }

    // 检查配置是否已加载
    public boolean isConfigReady() {
        if (Minecraft.getMinecraft().theWorld != null && !Minecraft.getMinecraft().isSingleplayer()) {
            // 多人游戏：检查是否已从服务器加载配置
            return clientConfigLoaded;
        } else {
            // 单人游戏：检查本地配置是否已初始化
            return initialized;
        }
    }

    public void executeReward(EntityPlayer player, int rewardIndex) {
        if (player == null) {
            return;
        }

        List<RewardConfig> currentRewards;
        if (player.worldObj.isRemote) {
            if (!clientRewards.isEmpty()) {
                currentRewards = clientRewards;
            } else {
                currentRewards = rewards;
            }
        } else {
            currentRewards = rewards;
        }

        if (currentRewards == null || rewardIndex < 0 || rewardIndex >= currentRewards.size()) {
            LOGGER.warn("无效的奖励索引: {} 或奖励列表为空", rewardIndex);
            return;
        }

        RewardConfig reward = currentRewards.get(rewardIndex);
        if (reward == null) {
            LOGGER.warn("奖励配置为空，索引: {}", rewardIndex);
            return;
        }

        if (!hasRemainingUses(player, rewardIndex, reward)) {
            LOGGER.warn("奖励 {} 已达到使用次数上限", reward.displayName);
            if (!player.worldObj.isRemote) {
                player.addChatMessage(new net.minecraft.util.ChatComponentText("This wish has reached its usage limit!"));
            }
            return;
        }

        try {
            switch (reward.rewardType) {
                case "ITEM":
                    if (player.worldObj.isRemote) {
                        JRMCorePacket packet = new JRMCorePacket(reward.rewardValue, JRMCorePacket.TYPE_GIVE_ITEM);
                        DBCExpansion.network.sendToServer(packet);
                    } else {
                        giveItemRewardDirect(player, reward.rewardValue);
                    }
                    break;

                case "COMMAND":
                    if (player.worldObj.isRemote) {
                        List<String> allCommands = reward.getAllCommands();
                        for (int i = 0; i < allCommands.size(); i++) {
                            String command = allCommands.get(i);
                            if (command != null) {
                                JRMCorePacket packet = new JRMCorePacket(command, JRMCorePacket.TYPE_EXECUTE_COMMAND);
                                DBCExpansion.network.sendToServer(packet);
                            }
                        }
                    } else {
                        List<String> allCommands = reward.getAllCommands();
                        for (int i = 0; i < allCommands.size(); i++) {
                            String command = allCommands.get(i);
                            if (command != null) {
                                executeCommandRewardDirect(player, command);
                            }
                        }
                    }
                    break;

                case "DBC_SET_INT":
                    giveDBCIntReward(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_INT":
                    giveDBCIntReward(player, reward.rewardValue, false);
                    break;
                case "DBC_SET_FLOAT":
                    giveDBCFloatReward(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_FLOAT":
                    giveDBCFloatReward(player, reward.rewardValue, false);
                    break;
                case "DBC_SET_BYTE":
                    giveDBCByteReward(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_BYTE":
                    giveDBCByteReward(player, reward.rewardValue, false);
                    break;
                case "DBC_RECOVERY":
                    giveDBCRecovery(player);
                    break;

                default:
                    break;
            }
            recordUse(player, rewardIndex, reward);

            player.playSound("random.orb", 1.0F, 1.0F);
        } catch (Exception e) {
            LOGGER.error("执行奖励失败: {}", e.getMessage(), e);
        }
    }

    public boolean hasRemainingUses(EntityPlayer player, int rewardIndex, RewardConfig reward) {
        if (reward == null) return false;

        NBTTagCompound playerData = player.getEntityData();
        String usesKey = dragonType.getNbtKey() + "_uses_" + rewardIndex;

        int currentUses = playerData.getInteger(usesKey);
        return currentUses + reward.usesPerWish <= reward.maxUses;
    }

    public void recordUse(EntityPlayer player, int rewardIndex, RewardConfig reward) {
        if (reward == null) return;

        NBTTagCompound playerData = player.getEntityData();
        String usesKey = dragonType.getNbtKey() + "_uses_" + rewardIndex;

        int currentUses = playerData.getInteger(usesKey);
        currentUses += reward.usesPerWish;
        playerData.setInteger(usesKey, currentUses);
    }

    public int getUsedCount(EntityPlayer player, int rewardIndex) {
        NBTTagCompound playerData = player.getEntityData();
        String usesKey = dragonType.getNbtKey() + "_uses_" + rewardIndex;
        return playerData.getInteger(usesKey);
    }

    public int getRemainingUses(EntityPlayer player, int rewardIndex, RewardConfig reward) {
        if (reward == null) return 0;
        int used = getUsedCount(player, rewardIndex);
        return Math.max(0, reward.maxUses - used);
    }

    private void giveItemRewardDirect(EntityPlayer player, String rewardValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) {
                LOGGER.warn("奖励值为空，无法给予物品奖励");
                return;
            }

            String[] parts = rewardValue.split(",");
            String itemId = parts[0];
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            int meta = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;

            Item item = (Item) Item.itemRegistry.getObject(itemId);
            if (item != null) {
                ItemStack stack = new ItemStack(item, amount, meta);
                if (!player.inventory.addItemStackToInventory(stack)) {
                    player.entityDropItem(stack, 0.5F);
                }
                player.inventoryContainer.detectAndSendChanges();
            } else {
                LOGGER.warn("物品不存在: {}", itemId);
            }
        } catch (Exception e) {
            LOGGER.error("给与物品失败: {}", e.getMessage(), e);
        }
    }

    private void executeCommandRewardDirect(EntityPlayer player, String command) {
        try {
            if (command == null || command.isEmpty()) {
                LOGGER.warn("命令为空，无法执行");
                return;
            }

            String processedCommand = command.replace("@p", player.getCommandSenderName());
            LOGGER.info("[服务器] 执行命令: {}", processedCommand);

            MinecraftServer server = MinecraftServer.getServer();
            if (server != null) {
                int result = server.getCommandManager().executeCommand(player, processedCommand);
                LOGGER.info("[服务器] 命令执行结果: {}", result);
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] 执行命令失败: {}", e.getMessage(), e);
        }
    }

    private void giveDBCIntReward(EntityPlayer player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) {
                LOGGER.warn("DBC整数奖励值为空");
                return;
            }

            String[] parts = rewardValue.split(",");
            if (parts.length < 2) {
                return;
            }
            String key = parts[0];
            int value = Integer.parseInt(parts[1]);
            JRMCorePacket packet = new JRMCorePacket(key, value, setValue ? JRMCorePacket.TYPE_SET_INT : JRMCorePacket.TYPE_ADD_INT);
            DBCExpansion.network.sendToServer(packet);
        } catch (Exception e) {
            LOGGER.error("DBC整数奖励失败: {}", e.getMessage(), e);
        }
    }

    private void giveDBCFloatReward(EntityPlayer player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) {
                LOGGER.warn("DBC浮点数奖励值为空");
                return;
            }

            String[] parts = rewardValue.split(",");
            if (parts.length < 2) {
                return;
            }
            String key = parts[0];
            float value = Float.parseFloat(parts[1]);
            JRMCorePacket packet = new JRMCorePacket(key, value, setValue ? JRMCorePacket.TYPE_SET_FLOAT : JRMCorePacket.TYPE_ADD_FLOAT);
            DBCExpansion.network.sendToServer(packet);
        } catch (Exception e) {
            LOGGER.error("DBC浮点数奖励失败: {}", e.getMessage(), e);
        }
    }

    private void giveDBCByteReward(EntityPlayer player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) {
                LOGGER.warn("DBC字节奖励值为空");
                return;
            }

            String[] parts = rewardValue.split(",");
            if (parts.length < 2) {
                return;
            }
            String key = parts[0];
            byte value = Byte.parseByte(parts[1]);
            JRMCorePacket packet = new JRMCorePacket(key, value, setValue ? JRMCorePacket.TYPE_SET_BYTE : JRMCorePacket.TYPE_ADD_BYTE);
            DBCExpansion.network.sendToServer(packet);
        } catch (Exception e) {
            LOGGER.error("DBC字节奖励失败: {}", e.getMessage(), e);
        }
    }

    private void giveDBCRecovery(EntityPlayer player) {
        try {
            JRMCorePacket packet = new JRMCorePacket(JRMCorePacket.TYPE_RECOVERY);
            DBCExpansion.network.sendToServer(packet);
        } catch (Exception e) {
            LOGGER.error("DBC恢复失败: {}", e.getMessage(), e);
        }
    }

    public void sendConfigToClient(EntityPlayerMP player) {
        try {
            if (!initialized) {
                init();
            }

            if (rewards == null) {
                LOGGER.warn("奖励列表为空，无法发送配置到客户端");
                return;
            }

            List<ConfigDataPacket.RewardData> rewardDataList = new ArrayList<>();
            for (RewardConfig reward : rewards) {
                if (reward != null) {
                    rewardDataList.add(new ConfigDataPacket.RewardData(
                        reward.displayName,
                        reward.rewardType,
                        reward.rewardValue,
                        reward.rewardCommands, // 这里发送的 rewardCommands 可能是空的，但客户端会根据 rewardType 处理
                        reward.maxUses,
                        reward.usesPerWish
                    ));
                }
            }

            ConfigDataPacket packet = ConfigDataPacket.fromRewardDataList(rewardDataList, dragonType.getManagerIndex());
            DBCExpansion.network.sendTo(packet, player);
            LOGGER.debug("[服务器] 已发送{}配置到客户端，奖励数量: {}",
                dragonType.getName(), rewardDataList.size());
        } catch (Exception e) {
            LOGGER.error("发送配置到客户端失败", e);
        }
    }

    /**
     * 获取指定索引的奖励配置（线程安全）
     */
    public RewardConfig getReward(int rewardIndex) {
        if (rewards == null || rewardIndex < 0 || rewardIndex >= rewards.size()) {
            return null;
        }
        return rewards.get(rewardIndex);
    }

    /**
     * 服务器端直接执行奖励（不经过网络包，由 RewardExecutionPacket.Handler 调用）。
     * 此方法假定调用前已完成许愿次数和奖励使用上限的验证。
     */
    public void executeRewardServer(EntityPlayerMP player, int rewardIndex) {
        if (player == null) return;
        if (rewards == null || rewardIndex < 0 || rewardIndex >= rewards.size()) {
            LOGGER.warn("[服务器] 无效奖励索引: {}", rewardIndex);
            return;
        }

        RewardConfig reward = rewards.get(rewardIndex);
        if (reward == null) {
            LOGGER.warn("[服务器] 奖励配置为空，索引: {}", rewardIndex);
            return;
        }

        try {
            switch (reward.rewardType) {
                case "ITEM":
                    giveItemRewardDirect(player, reward.rewardValue);
                    break;

                case "COMMAND": {
                    List<String> allCommands = reward.getAllCommands();
                    for (int i = 0; i < allCommands.size(); i++) {
                        String command = allCommands.get(i);
                        if (command != null) {
                            executeCommandRewardDirect(player, command);
                        }
                    }
                    break;
                }

                case "DBC_SET_INT":
                    serverSetDBCInt(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_INT":
                    serverSetDBCInt(player, reward.rewardValue, false);
                    break;
                case "DBC_SET_FLOAT":
                    serverSetDBCFloat(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_FLOAT":
                    serverSetDBCFloat(player, reward.rewardValue, false);
                    break;
                case "DBC_SET_BYTE":
                    serverSetDBCByte(player, reward.rewardValue, true);
                    break;
                case "DBC_ADD_BYTE":
                    serverSetDBCByte(player, reward.rewardValue, false);
                    break;
                case "DBC_RECOVERY":
                    serverDoFullRecovery(player);
                    break;

                default:
                    LOGGER.warn("[服务器] 未知奖励类型: {}", reward.rewardType);
                    break;
            }

            player.playSound("random.orb", 1.0F, 1.0F);
        } catch (Exception e) {
            LOGGER.error("[服务器] 执行奖励失败: {}", e.getMessage(), e);
            throw e; // 让调用方捕获以回滚状态
        }
    }

    private void serverSetDBCInt(EntityPlayerMP player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) return;
            String[] parts = rewardValue.split(",");
            if (parts.length < 2) return;
            String key = parts[0];
            int value = Integer.parseInt(parts[1]);
            if (setValue) {
                JinRyuu.JRMCore.JRMCoreH.setInt(value, player, key);
            } else {
                int current = JinRyuu.JRMCore.JRMCoreH.getInt(player, key);
                JinRyuu.JRMCore.JRMCoreH.setInt(current + value, player, key);
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] DBC整数操作失败: {}", e.getMessage(), e);
        }
    }

    private void serverSetDBCFloat(EntityPlayerMP player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) return;
            String[] parts = rewardValue.split(",");
            if (parts.length < 2) return;
            String key = parts[0];
            float value = Float.parseFloat(parts[1]);
            if (setValue) {
                JinRyuu.JRMCore.JRMCoreH.setFloat(value, player, key);
            } else {
                float current = JinRyuu.JRMCore.JRMCoreH.getFloat(player, key);
                JinRyuu.JRMCore.JRMCoreH.setFloat(current + value, player, key);
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] DBC浮点数操作失败: {}", e.getMessage(), e);
        }
    }

    private void serverSetDBCByte(EntityPlayerMP player, String rewardValue, boolean setValue) {
        try {
            if (rewardValue == null || rewardValue.isEmpty()) return;
            String[] parts = rewardValue.split(",");
            if (parts.length < 2) return;
            String key = parts[0];
            byte value = Byte.parseByte(parts[1]);
            if (setValue) {
                JinRyuu.JRMCore.JRMCoreH.setByte(value, player, key);
            } else {
                byte current = JinRyuu.JRMCore.JRMCoreH.getByte(player, key);
                JinRyuu.JRMCore.JRMCoreH.setByte((byte)(current + value), player, key);
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] DBC字节操作失败: {}", e.getMessage(), e);
        }
    }

    private void serverDoFullRecovery(EntityPlayerMP player) {
        try {
            JinRyuu.JRMCore.JRMCoreH.setInt(100, player, "jrmcBdy");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcState");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcState2");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcRelease");
            JinRyuu.JRMCore.JRMCoreH.setInt(1000, player, "jrmcStamina");
            net.minecraft.nbt.NBTTagCompound nbt = JinRyuu.JRMCore.JRMCoreH.nbt(player, "pres");
            nbt.setInteger("jrmcHar4va", 0);
            String StE = nbt.getString("jrmcStatusEff");
            StE = JinRyuu.JRMCore.JRMCoreH.StusEfcts(19, StE, nbt, false);
            JinRyuu.JRMCore.JRMCoreH.StusEfcts(13, StE, nbt, false);
        } catch (Exception e) {
            LOGGER.error("[服务器] 恢复失败: {}", e.getMessage(), e);
        }
    }

    // 静态方法 - 用于访问不同龙的管理器
    public static void initAll() {
        for (DragonType type : DragonType.values()) {
            getInstance(type).init();
        }
    }

    public static void executeReward(EntityPlayer player, int rewardIndex, DragonType dragonType) {
        getInstance(dragonType).executeReward(player, rewardIndex);
    }

    public static void sendConfigToClient(EntityPlayerMP player, DragonType dragonType) {
        getInstance(dragonType).sendConfigToClient(player);
    }

    public static List<RewardConfig> getRewards(DragonType dragonType) {
        return getInstance(dragonType).getRewards();
    }

    public static void requestServerConfig(DragonType dragonType) {
        getInstance(dragonType).requestServerConfig();
    }

    public static boolean isConfigReady(DragonType dragonType) {
        return getInstance(dragonType).isConfigReady();
    }

    public static DragonType getDragonTypeByIndex(int index) {
        for (DragonType type : DragonType.values()) {
            if (type.getManagerIndex() == index) {
                return type;
            }
        }
        return DragonType.DAIMA_PORUNGA; // 默认返回
    }
}
