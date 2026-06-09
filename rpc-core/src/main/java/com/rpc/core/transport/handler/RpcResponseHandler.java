package com.rpc.core.transport.handler;

import com.rpc.protocol.message.MessageType;
import com.rpc.protocol.message.RpcMessage;
import com.rpc.protocol.message.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RPC 响应处理器（客户端）
 * 接收服务端返回的 RPC 响应，完成异步回调
 */
public class RpcResponseHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcResponseHandler.class);

    /** requestId → CompletableFuture<RpcResponse> */
    private final Map<Long, CompletableFuture<RpcResponse>> pendingRequests = new ConcurrentHashMap<>();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage rpcMessage) {
        if (rpcMessage.getMessageType() != MessageType.RESPONSE.getCode()) {
            log.warn("收到非响应类型消息: {}", rpcMessage.getMessageType());
            return;
        }

        RpcResponse rpcResponse = (RpcResponse) rpcMessage.getBody();
        long requestId = rpcMessage.getRequestId();

        // 查找并完成回调
        CompletableFuture<RpcResponse> future = pendingRequests.remove(requestId);
        if (future != null) {
            future.complete(rpcResponse);
            log.debug("收到RPC响应: requestId={}, success={}", requestId, rpcResponse.isSuccess());
        } else {
            log.warn("未找到对应的请求回调: requestId={}", requestId);
        }
    }

    /**
     * 注册请求回调
     *
     * @param requestId 请求 ID
     * @param future    异步回调
     */
    public void registerCallback(long requestId, CompletableFuture<RpcResponse> future) {
        pendingRequests.put(requestId, future);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("RPC响应处理器异常", cause);
        ctx.close();
    }
}
