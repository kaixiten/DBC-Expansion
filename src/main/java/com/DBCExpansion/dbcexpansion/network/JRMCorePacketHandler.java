package com.DBCExpansion.dbcexpansion.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.util.MathHelper;

public class JRMCorePacketHandler implements IMessageHandler<JRMCorePacket, IMessage> {
    @Override
    public IMessage onMessage(JRMCorePacket message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;

        try {
            switch (message.getType()) {
                case JRMCorePacket.TYPE_SET_INT:
                    JinRyuu.JRMCore.JRMCoreH.setInt(message.getIntValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_INT:
                    int currentInt = JinRyuu.JRMCore.JRMCoreH.getInt(player, message.getKey());
                    JinRyuu.JRMCore.JRMCoreH.setInt(currentInt + message.getIntValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_SET_FLOAT:
                    JinRyuu.JRMCore.JRMCoreH.setFloat(message.getFloatValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_FLOAT:
                    float currentFloat = JinRyuu.JRMCore.JRMCoreH.getFloat(player, message.getKey());
                    JinRyuu.JRMCore.JRMCoreH.setFloat(currentFloat + message.getFloatValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_SET_BYTE:
                    JinRyuu.JRMCore.JRMCoreH.setByte(message.getByteValue(), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_ADD_BYTE:
                    byte currentByte = JinRyuu.JRMCore.JRMCoreH.getByte(player, message.getKey());
                    JinRyuu.JRMCore.JRMCoreH.setByte((byte)(currentByte + message.getByteValue()), player, message.getKey());
                    break;

                case JRMCorePacket.TYPE_RECOVERY:
                    doFullRecovery(player);
                    break;

                // 新增：处理物品奖励
                case JRMCorePacket.TYPE_GIVE_ITEM:
                    System.out.println("[服务器] 收到物品奖励请求: " + message.getStringValue());
                    giveItemReward(player, message.getStringValue());
                    break;

                // 新增：处理命令奖励
                case JRMCorePacket.TYPE_EXECUTE_COMMAND:
                    System.out.println("[服务器] 收到命令奖励请求: " + message.getStringValue());
                    executeCommandReward(player, message.getStringValue());
                    break;

                default:
                    System.err.println("[服务器] 未知的数据包类型: " + message.getType());
                    break;
            }
        } catch (Exception e) {
            System.err.println("[服务器] 处理数据包失败: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    private void doFullRecovery(EntityPlayer player) {
        try {
            JinRyuu.JRMCore.JRMCoreH.setInt(100, player, "jrmcBdy");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcState");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcState2");
            JinRyuu.JRMCore.JRMCoreH.setByte(0, player, "jrmcRelease");
            JinRyuu.JRMCore.JRMCoreH.setInt(1000, player, "jrmcStamina");

            // 处理 pres NBT
            NBTTagCompound nbt = JinRyuu.JRMCore.JRMCoreH.nbt(player, "pres");
            nbt.setInteger("jrmcHar4va", 0);

            // 清除状态效果
            String StE = nbt.getString("jrmcStatusEff");
            StE = JinRyuu.JRMCore.JRMCoreH.StusEfcts(19, StE, nbt, false);
            JinRyuu.JRMCore.JRMCoreH.StusEfcts(13, StE, nbt, false);

        } catch (Exception e) {
            System.err.println("[服务器] 恢复失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 新增：服务器端给与物品方法
    private void giveItemReward(EntityPlayer player, String rewardValue) {
        try {
            System.out.println("[服务器] 给与物品: " + rewardValue);
            String[] parts = rewardValue.split(",");
            String itemId = parts[0];
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            int meta = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;

            Item item = (Item) Item.itemRegistry.getObject(itemId);
            if (item != null) {
                ItemStack stack = new ItemStack(item, amount, meta);
                if (!player.inventory.addItemStackToInventory(stack)) {
                    player.entityDropItem(stack, 0.5F);
                    System.out.println("[服务器] 物品栏满，物品掉落: " + amount + " 个 " + itemId);
                } else {
                    System.out.println("[服务器] 成功给予玩家 " + amount + " 个 " + itemId);
                }
                player.inventoryContainer.detectAndSendChanges();
            } else {
                System.err.println("[服务器] 物品不存在: " + itemId);
            }
        } catch (Exception e) {
            System.err.println("[服务器] 给与物品失败: " + rewardValue);
            e.printStackTrace();
        }
    }

    private void executeCommandReward(EntityPlayer player, String command) {
        try {
            runCommand(player, command, player);
        } catch (Exception e) {
            e.printStackTrace();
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
