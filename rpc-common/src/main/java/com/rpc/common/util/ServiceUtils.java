package com.rpc.common.util;

public class ServiceUtils {

    private static final String DEFAULT_VERSION = "1.0.0";

    /**
     * 构建服务唯一标识：interfaceName:version
     */
    public static String buildServiceKey(String interfaceName, String version) {
        return interfaceName + ":" + (version == null || version.isEmpty() ? DEFAULT_VERSION : version);
    }

    /**
     * 从服务 key 中解析接口名
     */
    public static String getInterfaceName(String serviceKey) {
        if (serviceKey == null || !serviceKey.contains(":")) {
            return serviceKey;
        }
        return serviceKey.substring(0, serviceKey.lastIndexOf(":"));
    }

    /**
     * 从服务 key 中解析版本号
     */
    public static String getVersion(String serviceKey) {
        if (serviceKey == null || !serviceKey.contains(":")) {
            return DEFAULT_VERSION;
        }
        return serviceKey.substring(serviceKey.lastIndexOf(":") + 1);
    }
}
