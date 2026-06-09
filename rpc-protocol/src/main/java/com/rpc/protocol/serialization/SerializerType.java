package com.rpc.protocol.serialization;

public enum SerializerType {

    JSON((byte) 0x01, "JSON序列化"),
    KRYO((byte) 0x02, "Kryo序列化"),
    HESSIAN((byte) 0x03, "Hessian序列化"),
    PROTOBUF((byte) 0x04, "Protobuf序列化");

    private final byte code;
    private final String description;

    SerializerType(byte code, String description) {
        this.code = code;
        this.description = description;
    }

    public byte getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static SerializerType fromCode(byte code) {
        for (SerializerType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
