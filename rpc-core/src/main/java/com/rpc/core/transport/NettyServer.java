package com.rpc.core.transport;

import com.rpc.core.registry.DefaultServiceRegistry;
import com.rpc.core.transport.handler.RpcRequestHandler;
import com.rpc.protocol.codec.RpcMessageDecoder;
import com.rpc.protocol.codec.RpcMessageEncoder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

/**
 * Netty 服务端
 * 接收 Consumer 的 RPC 请求并转发给请求处理器
 */
public class NettyServer {

    private static final Logger log = LoggerFactory.getLogger(NettyServer.class);

    private final int port;
    private final DefaultServiceRegistry serviceRegistry;

    public NettyServer(int port, DefaultServiceRegistry serviceRegistry) {
        this.port = port;
        this.serviceRegistry = serviceRegistry;
    }

    /**
     * 启动 Netty 服务端
     */
    public void start() {
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.INFO))
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline()
                                    // 空闲检测（读空闲 30s 触发）
                                    .addLast(new IdleStateHandler(30, 0, 0, TimeUnit.SECONDS))
                                    // 编解码器
                                    .addLast(new RpcMessageEncoder())
                                    .addLast(new RpcMessageDecoder())
                                    // 请求处理器
                                    .addLast(new RpcRequestHandler(serviceRegistry));
                        }
                    });

            // 绑定端口
            ChannelFuture future = bootstrap.bind(port).sync();
            log.info("Netty 服务端启动成功，监听端口: {}", port);

            // 等待关闭
            future.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            log.error("Netty 服务端启动失败", e);
            Thread.currentThread().interrupt();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }
}
