package com.rpc.core.registry;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认服务注册实现（Phase 1）
 * 基于内存 Map，单机版，用于开发和测试
 * Phase 2 将替换为 ZooKeeper 实现
 */
public class DefaultServiceRegistry implements ServiceRegistry {

    private static final Logger log = LoggerFactory.getLogger(DefaultServiceRegistry.class);

    /** serviceName → Service实例 */
    private final Map<String, Object> serviceMap = new ConcurrentHashMap<>();

    /** 已注册的服务名称集合 */
    private final Set<String> registeredServices = ConcurrentHashMap.newKeySet();

    @Override
    public void register(String serviceName, Object service) {
        if (serviceName == null || serviceName.isEmpty()) {
            throw new IllegalArgumentException("服务名称不能为空");
        }

        // 同一服务只注册一次
        if (registeredServices.add(serviceName)) {
            serviceMap.put(serviceName, service);
            log.info("服务注册成功: {} -> {}", serviceName, service.getClass().getName());
        } else {
            log.warn("服务已存在，跳过注册: {}", serviceName);
        }
    }

    /**
     * 获取服务实例
     */
    public Object getService(String serviceName) {
        Object service = serviceMap.get(serviceName);
        if (service == null) {
            log.error("服务不存在: {}", serviceName);
            throw new RpcException(RpcError.SERVICE_NOT_FOUND, serviceName);
        }
        return service;
    }

    /**
     * 移除服务
     */
    public void removeService(String serviceName) {
        serviceMap.remove(serviceName);
        registeredServices.remove(serviceName);
        log.info("服务已移除: {}", serviceName);
    }
}
