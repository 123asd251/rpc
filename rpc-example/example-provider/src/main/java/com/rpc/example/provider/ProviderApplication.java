package com.rpc.example.provider;

import com.rpc.common.factory.SingletonFactory;
import com.rpc.core.registry.DefaultServiceRegistry;
import com.rpc.core.transport.NettyServer;
import com.rpc.example.api.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 服务提供方启动类
 *
 * 启动流程：
 * 1. 创建服务实例
 * 2. 注册到本地注册中心
 * 3. 启动 Netty Server
 */
public class ProviderApplication {

    private static final Logger log = LoggerFactory.getLogger(ProviderApplication.class);

    public static void main(String[] args) {
        int port = 8088;

        // 1. 创建服务实例
        UserService userService = new UserServiceImpl();

        // 2. 注册服务
        DefaultServiceRegistry serviceRegistry = new DefaultServiceRegistry();
        serviceRegistry.register(UserService.class.getName(), userService);

        // 3. 启动 Netty Server
        log.info("Provider 启动中，监听端口: {}", port);
        NettyServer server = new NettyServer(port, serviceRegistry);
        server.start();
    }
}
