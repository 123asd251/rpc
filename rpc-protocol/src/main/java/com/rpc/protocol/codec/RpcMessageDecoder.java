package com.rpc.protocol.codec;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import com.rpc.protocol.message.MessageType;
import com.rpc.protocol.message.RpcMessage;
import com.rpc.protocol.message.RpcRequest;
import com.rpc.protocol.message.RpcResponse;
import com.rpc.protocol.serialization.JsonSerializer;
import com.rpc.protocol.serialization.Serializer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * RPC 消息解码器
 */
public class RpcMessageDecoder extends ByteToMessageDecoder {

    private static final Logger log = LoggerFactory.getLogger(RpcMessageDecoder.class);

    private static final int HEADER_LENGTH = 21; // 4+1+1+1+1+1+8+4

    private final Serializer serializer;

    public RpcMessageDecoder() {
        this.serializer = new JsonSerializer();
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        // 1. 检查可读字节数是否足够（头部长度）
        if (in.readableBytes() < HEADER_LENGTH) {
            return;
        }

        // 2. 标记读取位置（方便回退）
        in.markReaderIndex();

        // 3. 读取魔数
        int magicNumber = in.readInt();
        if (magicNumber != RpcMessage.MAGIC_NUMBER) {
            log.error("魔数校验失败: expected={}, actual={}", RpcMessage.MAGIC_NUMBER, magicNumber);
            in.resetReaderIndex();
            throw new RpcException(RpcError.UNKNOWN_PROTOCOL);
        }

        // 4. 读取协议头
        byte version = in.readByte();
        byte serializerType = in.readByte();
        byte messageType = in.readByte();
        byte statusCode = in.readByte();
        in.readByte(); // 扩展位，跳过
        long requestId = in.readLong();
        int dataLength = in.readInt();

        // 5. 检查数据部分是否完整
        if (in.readableBytes() < dataLength) {
            in.resetReaderIndex();
            return;
        }

        // 6. 读取数据内容
        byte[] data = new byte[dataLength];
        in.readBytes(data);

        // 7. 反序列化
        Object body;
        MessageType mt = MessageType.fromCode(messageType);
        if (mt == null) {
            log.error("未知消息类型: {}", messageType);
            throw new RpcException(RpcError.UNKNOWN_PROTOCOL);
        }

        switch (mt) {
            case REQUEST:
                body = serializer.deserialize(data, RpcRequest.class);
                break;
            case RESPONSE:
                body = serializer.deserialize(data, RpcResponse.class);
                break;
            case HEARTBEAT:
                body = null;
                break;
            default:
                throw new RpcException(RpcError.UNKNOWN_PROTOCOL);
        }

        // 8. 构建 RpcMessage
        RpcMessage rpcMessage = RpcMessage.builder()
                .magicNumber(magicNumber)
                .version(version)
                .serializerType(serializerType)
                .messageType(messageType)
                .statusCode(statusCode)
                .requestId(requestId)
                .dataLength(dataLength)
                .body(body)
                .build();

        out.add(rpcMessage);
        log.debug("解码RPC消息: requestId={}, messageType={}", requestId, messageType);
    }
}
