package com.rpc.protocol.codec;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import com.rpc.protocol.message.RpcMessage;
import com.rpc.protocol.serialization.JsonSerializer;
import com.rpc.protocol.serialization.Serializer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RPC 消息编码器
 *
 * 消息格式:
 * ┌──────────────────────────────────────────┐
 * │ 魔数 (4B) │ 版本 (1B) │ 序列化类型 (1B)  │
 * ├──────────────────────────────────────────┤
 * │ 消息类型 (1B) │ 状态码 (1B) │ 扩展 (1B)  │
 * ├──────────────────────────────────────────┤
 * │ 请求 ID (8B)                              │
 * ├──────────────────────────────────────────┤
 * │ 数据长度 (4B)                             │
 * ├──────────────────────────────────────────┤
 * │ 数据内容 (变长)                            │
 * └──────────────────────────────────────────┘
 */
public class RpcMessageEncoder extends MessageToByteEncoder<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcMessageEncoder.class);

    private final Serializer serializer;

    public RpcMessageEncoder() {
        this.serializer = new JsonSerializer();
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMessage msg, ByteBuf out) {
        try {
            // 1. 魔数 (4字节)
            out.writeInt(RpcMessage.MAGIC_NUMBER);

            // 2. 版本 (1字节)
            out.writeByte(msg.getVersion());

            // 3. 序列化类型 (1字节)
            out.writeByte(msg.getSerializerType());

            // 4. 消息类型 (1字节)
            out.writeByte(msg.getMessageType());

            // 5. 状态码 (1字节)
            out.writeByte(msg.getStatusCode());

            // 6. 扩展位 (1字节)
            out.writeByte(0);

            // 7. 请求 ID (8字节)
            out.writeLong(msg.getRequestId());

            // 8. 序列化消息体
            byte[] bodyBytes = serializer.serialize(msg.getBody());

            // 9. 数据长度 (4字节)
            out.writeInt(bodyBytes.length);

            // 10. 数据内容
            out.writeBytes(bodyBytes);

            log.debug("编码RPC消息: requestId={}, messageType={}, dataLength={}",
                    msg.getRequestId(), msg.getMessageType(), bodyBytes.length);
        } catch (Exception e) {
            log.error("编码RPC消息失败", e);
            throw new RpcException(RpcError.SERIALIZE_ERROR, e);
        }
    }
}
