package com.DBCExpansion.dbcexpansion.network;

import com.DBCExpansion.dbcexpansion.config.UnifiedRewardManager;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class GuiClosePacket implements IMessage {

    public int dragonTypeIndex;

    public GuiClosePacket() {}

    public GuiClosePacket(int dragonTypeIndex) {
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

    public static class Handler implements IMessageHandler<GuiClosePacket, IMessage> {
        @Override
        public IMessage onMessage(GuiClosePacket message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null) {
                UnifiedRewardManager.DragonType dragonType = UnifiedRewardManager.getDragonTypeByIndex(message.dragonTypeIndex);
            }
            return null;
        }
    }
}
