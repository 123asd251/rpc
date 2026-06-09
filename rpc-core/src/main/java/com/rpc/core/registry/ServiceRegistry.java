package com.rpc.core.registry;

/**
 * 服务注册接口
 * 服务提供方（Provider）启动时，将服务注册到注册中心
 */
public interface ServiceRegistry {

    /**
     * 注册服务
     *
     * @param serviceName 服务名称（接口全限定名）
     * @param service     服务实例
     */
    void register(String serviceName, Object service);
}
