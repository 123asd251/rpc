package com.rpc.common.exception;

public enum RpcError {
    SERVICE_NOT_FOUND("服务不存在"),
    SERVICE_INVOCATION_FAILURE("服务调用失败"),
    SERIALIZE_ERROR("序列化失败"),
    UNKNOWN_PROTOCOL("未知协议"),
    UNKNOWN_SERIALIZER("未知序列化器"),
    RESPONSE_ERROR("响应异常"),
    CLIENT_CONNECT_FAILURE("客户端连接失败");

    private final String message;

    RpcError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
