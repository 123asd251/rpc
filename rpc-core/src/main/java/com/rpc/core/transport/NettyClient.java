package com.rpc.core.transport;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import com.rpc.core.transport.handler.RpcResponseHandler;
import com.rpc.protocol.codec.RpcMessageDecoder;
import com.rpc.protocol.codec.RpcMessageEncoder;
import com.rpc.protocol.message.MessageType;
import com.rpc.protocol.message.RpcMessage;
import com.rpc.protocol.message.RpcRequest;
import com.rpc.protocol.message.RpcResponse;
import com.rpc.protocol.serialization.SerializerType;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Netty 客户端
 * 发送 RPC 请求到服务端
 */
public class NettyClient {

    private static final Logger log = LoggerFactory.getLogger(NettyClient.class);

    private final EventLoopGroup eventLoopGroup;
    private final Bootstrap bootstrap;
    private final Map<String, Channel> channelCache;
    private final AtomicLong requestIdGenerator = new AtomicLong(0);

    public NettyClient() {
        this.eventLoopGroup = new NioEventLoopGroup();
        this.bootstrap = new Bootstrap();
        this.channelCache = new ConcurrentHashMap<>();

        bootstrap.group(eventLoopGroup)
                .channel(NioSocketChannel.class)
                .handler(new LoggingHandler(LogLevel.INFO))
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .option(ChannelOption.TCP_NODELAY, true)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline()
                                .addLast(new IdleStateHandler(0, 0, 30, TimeUnit.SECONDS))
                                .addLast(new RpcMessageEncoder())
                                .addLast(new RpcMessageDecoder())
                                .addLast(new RpcResponseHandler());
                    }
                });
    }

    /**
     * 发送 RPC 请求
     *
     * @param request RPC 请求
     * @param address 服务端地址
     * @return 异步响应结果
     */
    public CompletableFuture<RpcResponse> sendRequest(RpcRequest request, InetSocketAddress address) {
        // 创建异步结果
        CompletableFuture<RpcResponse> resultFuture = new CompletableFuture<>();

        try {
            // 1. 生成请求 ID
            long requestId = requestIdGenerator.incrementAndGet();

            // 2. 包装为 RpcMessage
            RpcMessage rpcMessage = RpcMessage.builder()
                    .magicNumber(RpcMessage.MAGIC_NUMBER)
                    .version((byte) 1)
                    .serializerType(SerializerType.JSON.getCode())
                    .messageType(MessageType.REQUEST.getCode())
                    .requestId(requestId)
                    .body(request)
                    .build();

            // 3. 获取或创建 Channel
            Channel channel = getOrCreateChannel(address);

            // 4. 注册回调，等待响应
            RpcResponseHandler responseHandler = channel.pipeline().get(RpcResponseHandler.class);
            responseHandler.registerCallback(requestId, resultFuture);

            // 5. 发送请求
            channel.writeAndFlush(rpcMessage).addListener((ChannelFutureListener) future -> {
                if (future.isSuccess()) {
                    log.debug("RPC请求发送成功: requestId={}, {}#{}",
                            requestId, request.getInterfaceName(), request.getMethodName());
                } else {
                    future.channel().close();
                    resultFuture.completeExceptionally(
                            new RpcException(RpcError.CLIENT_CONNECT_FAILURE, future.cause()));
                    log.error("RPC请求发送失败: {}#{}", request.getInterfaceName(), request.getMethodName(), future.cause());
                }
            });
        } catch (Exception e) {
            log.error("RPC请求异常", e);
            resultFuture.completeExceptionally(e);
        }

        return resultFuture;
    }

    /**
     * 获取或创建 Channel（连接复用）
     */
    private Channel getOrCreateChannel(InetSocketAddress address) {
        String key = address.toString();
        Channel channel = channelCache.get(key);

        if (channel == null || !channel.isActive()) {
            try {
                ChannelFuture future = bootstrap.connect(address).sync();
                channel = future.channel();
                channelCache.put(key, channel);
                log.info("创建Netty连接: {}:{}", address.getHostName(), address.getPort());
            } catch (Exception e) {
                log.error("连接失败: {}:{}", address.getHostName(), address.getPort(), e);
                throw new RpcException(RpcError.CLIENT_CONNECT_FAILURE, e);
            }
        }

        return channel;
    }

    /**
     * 关闭客户端
     */
    public void shutdown() {
        eventLoopGroup.shutdownGracefully();
    }
}
