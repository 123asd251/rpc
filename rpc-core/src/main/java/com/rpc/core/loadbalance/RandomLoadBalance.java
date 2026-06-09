package com.rpc.core.loadbalance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机负载均衡
 * 从可用地址列表中随机选择一个
 */
public class RandomLoadBalance implements LoadBalance {

    private static final Logger log = LoggerFactory.getLogger(RandomLoadBalance.class);

    @Override
    public InetSocketAddress select(List<InetSocketAddress> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            throw new IllegalArgumentException("服务地址列表不能为空");
        }

        if (addresses.size() == 1) {
            return addresses.get(0);
        }

        int index = ThreadLocalRandom.current().nextInt(addresses.size());
        InetSocketAddress selected = addresses.get(index);
        log.debug("随机负载均衡选中: {}:{}", selected.getHostName(), selected.getPort());
        return selected;
    }
}
