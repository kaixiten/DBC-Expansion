package com.DBCExpansion.dbcexpansion.network;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ConfigDataPacket implements IMessage {

    public static class RewardData {
        public String displayName;
        public String rewardType;
        public String rewardValue;
        public List<String> rewardCommands;
        public int maxUses; // 最大使用次数
        public int usesPerWish; // 每次许愿消耗的次数

        public RewardData() {
            this.rewardCommands = new ArrayList<>();
            this.maxUses = 1;
            this.usesPerWish = 1;
        }

        public RewardData(String displayName, String rewardType, String rewardValue, List<String> rewardCommands) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = rewardValue != null ? rewardValue : "";
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
            this.maxUses = 1;
            this.usesPerWish = 1;
        }

        // 新增构造函数，包含使用次数参数
        public RewardData(String displayName, String rewardType, String rewardValue, List<String> rewardCommands, int maxUses, int usesPerWish) {
            this.displayName = displayName != null ? displayName : "";
            this.rewardType = rewardType != null ? rewardType : "";
            this.rewardValue = rewardValue != null ? rewardValue : "";
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
            this.maxUses = maxUses > 0 ? maxUses : 1;
            this.usesPerWish = usesPerWish > 0 ? usesPerWish : 1;
        }
    }

    public List<RewardData> rewards;
    public int dragonTypeIndex;

    public ConfigDataPacket() {}

    public ConfigDataPacket(List<RewardData> rewards, int dragonTypeIndex) {
        this.rewards = rewards != null ? rewards : new ArrayList<>();
        this.dragonTypeIndex = dragonTypeIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        try {
            this.dragonTypeIndex = buf.readInt();
            int size = buf.readInt();
            this.rewards = new ArrayList<>();

            for (int i = 0; i < size; i++) {
                String displayName = readString(buf);
                String rewardType = readString(buf);
                String rewardValue = readString(buf);

                int commandCount = buf.readInt();
                List<String> rewardCommands = new ArrayList<>();
                for (int j = 0; j < commandCount; j++) {
                    rewardCommands.add(readString(buf));
                }

                int maxUses = buf.readInt();
                int usesPerWish = buf.readInt();

                rewards.add(new RewardData(displayName, rewardType, rewardValue, rewardCommands, maxUses, usesPerWish));
            }
        } catch (Exception e) {
            DBCExpansion.LOG.error("从字节读取配置数据包失败", e);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        try {
            buf.writeInt(this.dragonTypeIndex);
            buf.writeInt(this.rewards.size());

            for (RewardData reward : this.rewards) {
                // 确保所有字段都不为null
                String displayName = reward.displayName != null ? reward.displayName : "";
                String rewardType = reward.rewardType != null ? reward.rewardType : "";
                String rewardValue = reward.rewardValue != null ? reward.rewardValue : "";

                writeString(buf, displayName);
                writeString(buf, rewardType);
                writeString(buf, rewardValue);

                List<String> commands = reward.rewardCommands != null ? reward.rewardCommands : new ArrayList<>();
                buf.writeInt(commands.size());
                for (String command : commands) {
                    writeString(buf, command != null ? command : "");
                }

                // 写入使用次数信息
                buf.writeInt(reward.maxUses);
                buf.writeInt(reward.usesPerWish);
            }
        } catch (Exception e) {
            DBCExpansion.LOG.error("写入字节配置数据包失败", e);
        }
    }

    private String readString(ByteBuf buf) {
        try {
            int length = buf.readInt();
            if (length < 0 || length > buf.readableBytes()) {
                return "";
            }
            byte[] bytes = new byte[length];
            buf.readBytes(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            DBCExpansion.LOG.error("读取字符串失败", e);
            return "";
        }
    }

    private void writeString(ByteBuf buf, String str) {
        try {
            byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
        } catch (Exception e) {
            DBCExpansion.LOG.error("写入字符串失败", e);
        }
    }

    public static class Handler implements IMessageHandler<ConfigDataPacket, IMessage> {
        @Override
        public IMessage onMessage(ConfigDataPacket message, MessageContext ctx) {
            try {
                // 根据dragonTypeIndex选择对应的管理器
                UnifiedRewardManager.DragonType dragonType = UnifiedRewardManager.getDragonTypeByIndex(message.dragonTypeIndex);
                UnifiedRewardManager manager = UnifiedRewardManager.getInstance(dragonType);
                manager.setClientConfig(message.rewards);
                DBCExpansion.LOG.info("成功处理配置数据包，神龙类型: {}, 奖励数量: {}",
                    dragonType.getName(), message.rewards.size());

                // 如果奖励 GUI 当前已打开，通知其刷新显示
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
                if (mc != null && mc.currentScreen instanceof com.DBCExpansion.dbcexpansion.gui.UnifiedGuiReward) {
                    com.DBCExpansion.dbcexpansion.gui.UnifiedGuiReward gui =
                        (com.DBCExpansion.dbcexpansion.gui.UnifiedGuiReward) mc.currentScreen;
                    gui.onServerConfigLoaded();
                }
            } catch (Exception e) {
                DBCExpansion.LOG.error("处理配置数据包失败", e);
            }
            return null;
        }
    }

    // 静态方法用于创建包
    public static ConfigDataPacket fromRewardDataList(List<RewardData> rewardDataList, int dragonTypeIndex) {
        return new ConfigDataPacket(rewardDataList, dragonTypeIndex);
    }
}
