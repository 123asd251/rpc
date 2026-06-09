package com.rpc.core.registry;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认服务发现实现（Phase 1）
 * 基于内存 Map，Provider 和 Consumer 在同一 JVM 内使用
 * Phase 2 将替换为 ZooKeeper 实现
 */
public class DefaultServiceDiscovery implements ServiceDiscovery {

    private static final Logger log = LoggerFactory.getLogger(DefaultServiceDiscovery.class);

    /** serviceName → 地址列表 */
    private final Map<String, List<InetSocketAddress>> serviceMap = new ConcurrentHashMap<>();

    public DefaultServiceDiscovery() {
    }

    /**
     * 手动注册服务地址（Phase 1 简化方案，Provider 直接调用）
     */
    public void registerAddress(String serviceName, InetSocketAddress address) {
        serviceMap.computeIfAbsent(serviceName, k -> new java.util.ArrayList<>()).add(address);
        log.info("服务地址注册: {} -> {}:{}", serviceName, address.getHostName(), address.getPort());
    }

    @Override
    public InetSocketAddress lookupService(String serviceName) {
        List<InetSocketAddress> addressList = serviceMap.get(serviceName);
        if (addressList == null || addressList.isEmpty()) {
            log.error("服务地址不存在: {}", serviceName);
            throw new RpcException(RpcError.SERVICE_NOT_FOUND, serviceName);
        }

        // Phase 1：简单返回第一个地址（后续由 LoadBalance 替换）
        InetSocketAddress address = addressList.get(0);
        log.debug("服务发现: {} -> {}:{}", serviceName, address.getHostName(), address.getPort());
        return address;
    }
}
