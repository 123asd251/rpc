package com.rpc.protocol.serialization;

/**
 * 序列化接口
 * Phase 2 将通过 SPI 机制扩展不同实现
 */
public interface Serializer {

    /**
     * 序列化对象为字节数组
     */
    <T> byte[] serialize(T obj);

    /**
     * 反序列化字节数组为对象
     */
    <T> T deserialize(byte[] data, Class<T> clazz);
}
