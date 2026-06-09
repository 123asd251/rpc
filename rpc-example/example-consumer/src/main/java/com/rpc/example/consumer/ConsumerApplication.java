package com.rpc.example.consumer;

import com.rpc.core.proxy.RpcClientProxy;
import com.rpc.example.api.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 服务调用方启动类
 *
 * 启动流程：
 * 1. 创建动态代理
 * 2. 通过代理调用远程服务
 */
public class ConsumerApplication {

    private static final Logger log = LoggerFactory.getLogger(ConsumerApplication.class);

    public static void main(String[] args) throws Exception {
        // 1. 创建代理对象
        RpcClientProxy rpcClientProxy = new RpcClientProxy();
        UserService userService = rpcClientProxy.getProxy(UserService.class);

        // ---- Phase 1 验证 ----
        // 注意：Phase 1 使用本地注册中心，Provider 和 Consumer 需要在同一 JVM
        // 但是 Consumer 通过 Netty 连接，所以需要先手动注册地址

        // 2. 手动让 Consumer 知道 Provider 的地址（Phase 1 简化）
        com.rpc.core.registry.DefaultServiceDiscovery discovery =
                new com.rpc.core.registry.DefaultServiceDiscovery();
        discovery.registerAddress(
                "com.rpc.example.api.UserService:1.0.0",
                new java.net.InetSocketAddress("127.0.0.1", 8088)
        );

        // 通过反射注入 serviceDiscovery（Phase 1 临时方案）
        var field = com.rpc.core.proxy.RpcClientProxy.class.getDeclaredField("serviceDiscovery");
        field.setAccessible(true);
        field.set(rpcClientProxy, discovery);

        // 3. 调用远程服务
        log.info("========== RPC 调用测试开始 ==========");
        log.info(">>> 调用 getUserNameById(1)");
        String userName = userService.getUserNameById(1);
        log.info(">>> 结果: {}", userName);

        log.info(">>> 调用 saveUser('张三', 25)");
        boolean result = userService.saveUser("张三", 25);
        log.info(">>> 结果: {}", result);

        log.info("========== RPC 调用测试结束 ==========");
    }
}
