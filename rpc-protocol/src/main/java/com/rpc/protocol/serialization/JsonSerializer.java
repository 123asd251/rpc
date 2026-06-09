package com.rpc.protocol.serialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * JSON 序列化实现（Phase 1）
 * 使用 Jackson 库，简单易懂，便于调试
 */
public class JsonSerializer implements Serializer {

    private static final Logger log = LoggerFactory.getLogger(JsonSerializer.class);

    private final ObjectMapper objectMapper;

    public JsonSerializer() {
        this.objectMapper = new ObjectMapper();
        // 忽略未知属性，提高兼容性
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public <T> byte[] serialize(T obj) {
        try {
            return objectMapper.writeValueAsBytes(obj);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败: {}", obj.getClass().getName(), e);
            throw new RpcException(RpcError.SERIALIZE_ERROR, e);
        }
    }

    @Override
    public <T> T deserialize(byte[] data, Class<T> clazz) {
        try {
            return objectMapper.readValue(data, clazz);
        } catch (IOException e) {
            log.error("JSON反序列化失败: {}", clazz.getName(), e);
            throw new RpcException(RpcError.SERIALIZE_ERROR, e);
        }
    }
}
