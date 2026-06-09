package com.rpc.protocol.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RPC 协议消息体
 * 包含协议头信息和数据内容
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcMessage {

    /** 魔数：用于快速校验是否为 RPC 协议 */
    public static final int MAGIC_NUMBER = 0xDABB;

    /** 魔数 */
    private int magicNumber;

    /** 协议版本 */
    private byte version;

    /** 序列化类型 */
    private byte serializerType;

    /** 消息类型（请求/响应/心跳） */
    private byte messageType;

    /** 状态码（响应时使用） */
    private byte statusCode;

    /** 请求 ID */
    private long requestId;

    /** 数据长度 */
    private int dataLength;

    /** 消息体（RpcRequest / RpcResponse） */
    private Object body;
}
