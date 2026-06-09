package com.DBCExpansion.dbcexpansion.network;

import JinRyuu.JRMCore.JRMCoreH;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JRMCorePacketHandler implements IMessageHandler<JRMCorePacket, IMessage> {
    private static final Logger LOGGER = LogManager.getLogger("DBCExpansion");
    @Override
    public IMessage onMessage(JRMCorePacket message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;

        try {
            switch (message.getType()) {
                case JRMCorePacket.TYPE_SET_INT:
                    JRMCoreH.setInt(message.getIntValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_INT:
                    int currentInt = JRMCoreH.getInt(player, message.getKey());
                    JRMCoreH.setInt(currentInt + message.getIntValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_SET_FLOAT:
                    JRMCoreH.setFloat(message.getFloatValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_FLOAT:
                    float currentFloat = JRMCoreH.getFloat(player, message.getKey());
                    JRMCoreH.setFloat(currentFloat + message.getFloatValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_SET_BYTE:
                    JRMCoreH.setByte(message.getByteValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_BYTE:
                    byte currentByte = JRMCoreH.getByte(player, message.getKey());
                    JRMCoreH.setByte((byte)(currentByte + message.getByteValue()), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_RECOVERY:
                    doFullRecovery(player);
                    break;

                // 处理物品奖励
                case JRMCorePacket.TYPE_GIVE_ITEM:
                    LOGGER.debug("[服务器] 收到物品奖励请求: {}", message.getStringValue());
                    giveItemReward(player, message.getStringValue());
                    break;

                // 处理命令奖励
                case JRMCorePacket.TYPE_EXECUTE_COMMAND:
                    LOGGER.debug("[服务器] 收到命令奖励请求: {}", message.getStringValue());
                    executeCommandReward(player, message.getStringValue());
                    break;

                default:
                    LOGGER.warn("[服务器] 未知的数据包类型: {}", message.getType());
                    break;
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] 处理数据包失败: {}", e.getMessage(), e);
        }

        return null;
    }

    private void doFullRecovery(EntityPlayer player) {
        try {
            JRMCoreH.setInt(100, player, "jrmcBdy");
            JRMCoreH.setByte(0, player, "jrmcState");
            JRMCoreH.setByte(0, player, "jrmcState2");
            JRMCoreH.setByte(0, player, "jrmcRelease");
            JRMCoreH.setInt(1000, player, "jrmcStamina");

            // 处理 pres NBT
            NBTTagCompound nbt = JRMCoreH.nbt(player, "pres");
            nbt.setInteger("jrmcHar4va", 0);

            // 清除状态效果
            String StE = nbt.getString("jrmcStatusEff");
            StE = JRMCoreH.StusEfcts(19, StE, nbt, false);
            JRMCoreH.StusEfcts(13, StE, nbt, false);

        } catch (Exception e) {
            LOGGER.error("[服务器] 恢复失败: {}", e.getMessage(), e);
        }
    }

    // 服务器端给与物品方法
    private void giveItemReward(EntityPlayer player, String rewardValue) {
        try {
            LOGGER.debug("[服务器] 给与物品: {}", rewardValue);
            String[] parts = rewardValue.split(",");
            String itemId = parts[0];
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            int meta = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;

            Item item = (Item) Item.itemRegistry.getObject(itemId);
            if (item != null) {
                ItemStack stack = new ItemStack(item, amount, meta);
                if (!player.inventory.addItemStackToInventory(stack)) {
                    player.entityDropItem(stack, 0.5F);
                    LOGGER.warn("[服务器] 物品栏满，物品掉落: {} 个 {}", amount, itemId);
                } else {
                    LOGGER.debug("[服务器] 成功给予玩家 {} 个 {}", amount, itemId);
                }
                player.inventoryContainer.detectAndSendChanges();
            } else {
                LOGGER.warn("[服务器] 物品不存在: {}", itemId);
            }
        } catch (Exception e) {
            LOGGER.error("[服务器] 给与物品失败: {}", rewardValue, e);
        }
    }

    private void executeCommandReward(EntityPlayer player, String command) {
        try {
            runCommand(player, command, player);
        } catch (Exception e) {
            LOGGER.error("[服务器] 执行命令奖励失败: {}", e.getMessage(), e);
        }
    }
    public static void runCommand(EntityPlayer executer, String command, EntityPlayer targetPlayer) {
        // 只替换 @p 占位符
        if (targetPlayer != null)
            command = command.replace("@p", targetPlayer.getCommandSenderName());

        command = command.trim();

        String[] commands = command.split("@x");

        TileEntityCommandBlock tile = new TileEntityCommandBlock();
        tile.setWorldObj(executer.worldObj);
        tile.xCoord = MathHelper.floor_double(executer.posX);
        tile.yCoord = MathHelper.floor_double(executer.posY);
        tile.zCoord = MathHelper.floor_double(executer.posZ);

        CommandBlockLogic logic = tile.func_145993_a();
        for (String cmd : commands) {
            logic.func_145752_a(cmd.trim());
            logic.func_145754_b("@Shenron"); // 固定名称
            logic.func_145755_a(executer.worldObj);
        }
    }
}
