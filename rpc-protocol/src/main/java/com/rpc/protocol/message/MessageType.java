package com.rpc.protocol.message;

public enum MessageType {

    REQUEST((byte) 0x01, "请求消息"),
    RESPONSE((byte) 0x02, "响应消息"),
    HEARTBEAT((byte) 0x03, "心跳消息");

    private final byte code;
    private final String description;

    MessageType(byte code, String description) {
        this.code = code;
        this.description = description;
    }

    public byte getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static MessageType fromCode(byte code) {
        for (MessageType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
