package com.DBCExpansion.dbcexpansion.network;

import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class ConfigRequestPacket implements IMessage {

    public int dragonTypeIndex;

    public ConfigRequestPacket() {}

    public ConfigRequestPacket(int dragonTypeIndex) {
        this.dragonTypeIndex = dragonTypeIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.dragonTypeIndex = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.dragonTypeIndex);
    }

    public static class Handler implements IMessageHandler<ConfigRequestPacket, IMessage> {
        @Override
        public IMessage onMessage(ConfigRequestPacket message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null) {
                // 根据dragonTypeIndex选择对应的管理器发送配置
                UnifiedRewardManager.DragonType dragonType = UnifiedRewardManager.getDragonTypeByIndex(message.dragonTypeIndex);
                UnifiedRewardManager manager = UnifiedRewardManager.getInstance(dragonType);
                manager.sendConfigToClient(player);
            }
            return null;
        }
    }
}
