package com.rpc.common.factory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单例工厂，保证每个类只有一个实例
 */
public class SingletonFactory {

    private static final Map<Class<?>, Object> INSTANCES = new ConcurrentHashMap<>();

    private SingletonFactory() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T getInstance(Class<T> clazz) {
        return (T) INSTANCES.computeIfAbsent(clazz, key -> {
            try {
                return key.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create singleton instance for " + clazz.getName(), e);
            }
        });
    }
}
