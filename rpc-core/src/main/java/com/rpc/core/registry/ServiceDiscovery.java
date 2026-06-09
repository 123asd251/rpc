package com.rpc.core.registry;

import java.net.InetSocketAddress;

/**
 * 服务发现接口
 * 服务调用方（Consumer）通过注册中心获取服务提供方地址
 */
public interface ServiceDiscovery {

    /**
     * 根据服务名称查找服务地址
     *
     * @param serviceName 服务名称
     * @return 服务提供方地址
     */
    InetSocketAddress lookupService(String serviceName);
}
