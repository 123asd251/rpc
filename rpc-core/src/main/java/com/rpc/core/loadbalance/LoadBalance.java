package com.rpc.core.loadbalance;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * 负载均衡接口
 * 从多个服务提供方地址中选择一个
 */
public interface LoadBalance {

    /**
     * 选择服务地址
     *
     * @param addresses 可用服务地址列表
     * @return 选中的服务地址
     */
    InetSocketAddress select(List<InetSocketAddress> addresses);
}
