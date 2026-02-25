package com.DBCExpansion.dbcexpansion.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public class JRMCorePacket implements IMessage {
    public static final byte TYPE_SET_INT = 0;
    public static final byte TYPE_ADD_INT = 1;
    public static final byte TYPE_SET_FLOAT = 2;
    public static final byte TYPE_ADD_FLOAT = 3;
    public static final byte TYPE_SET_BYTE = 4;
    public static final byte TYPE_ADD_BYTE = 5;
    public static final byte TYPE_RECOVERY = 6;

    public static final byte TYPE_GIVE_ITEM = 10;
    public static final byte TYPE_EXECUTE_COMMAND = 11;

    private String key;
    private float floatValue;
    private int intValue;
    private byte byteValue;
    private byte type;
    private String stringValue; // 新增：用于物品和命令的字符串值

    public JRMCorePacket() {}

    public JRMCorePacket(String key, int value, byte type) {
        this.key = key;
        this.intValue = value;
        this.type = type;
    }

    public JRMCorePacket(String key, float value, byte type) {
        this.key = key;
        this.floatValue = value;
        this.type = type;
    }

    public JRMCorePacket(String key, byte value, byte type) {
        this.key = key;
        this.byteValue = value;
        this.type = type;
    }

    public JRMCorePacket(byte type) {
        this.type = type;
    }

    public JRMCorePacket(String stringValue, byte type) {
        this.stringValue = stringValue;
        this.type = type;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.type = buf.readByte();

        if (type == TYPE_GIVE_ITEM || type == TYPE_EXECUTE_COMMAND) {
            int byteLength = buf.readInt();
            byte[] stringBytes = new byte[byteLength];
            buf.readBytes(stringBytes);
            this.stringValue = new String(stringBytes, java.nio.charset.StandardCharsets.UTF_8);

        } else if (type != TYPE_RECOVERY) {
            int keyByteLength = buf.readInt();
            byte[] keyBytes = new byte[keyByteLength];
            buf.readBytes(keyBytes);
            this.key = new String(keyBytes, java.nio.charset.StandardCharsets.UTF_8);

            switch (type) {
                case TYPE_SET_INT:
                case TYPE_ADD_INT:
                    this.intValue = buf.readInt();
                    break;
                case TYPE_SET_FLOAT:
                case TYPE_ADD_FLOAT:
                    this.floatValue = buf.readFloat();
                    break;
                case TYPE_SET_BYTE:
                case TYPE_ADD_BYTE:
                    this.byteValue = buf.readByte();
                    break;
            }
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(type);

        if (type == TYPE_GIVE_ITEM || type == TYPE_EXECUTE_COMMAND) {
            byte[] stringBytes = stringValue.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            buf.writeInt(stringBytes.length);
            buf.writeBytes(stringBytes);

        } else if (type != TYPE_RECOVERY) {
            byte[] keyBytes = key.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            buf.writeInt(keyBytes.length);
            buf.writeBytes(keyBytes);

            switch (type) {
                case TYPE_SET_INT:
                case TYPE_ADD_INT:
                    buf.writeInt(intValue);
                    break;
                case TYPE_SET_FLOAT:
                case TYPE_ADD_FLOAT:
                    buf.writeFloat(floatValue);
                    break;
                case TYPE_SET_BYTE:
                case TYPE_ADD_BYTE:
                    buf.writeByte(byteValue);
                    break;
            }
        }
    }

    public String getKey() { return key; }
    public int getIntValue() { return intValue; }
    public float getFloatValue() { return floatValue; }
    public byte getByteValue() { return byteValue; }
    public byte getType() { return type; }
    public String getStringValue() { return stringValue; } // 新增getter方法
}
