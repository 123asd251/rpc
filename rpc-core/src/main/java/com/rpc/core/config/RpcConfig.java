package com.rpc.core.config;

/**
 * RPC 框架配置
 * Phase 3 会通过 Spring Boot 的 @ConfigurationProperties 注入
 */
public class RpcConfig {

    /** 服务端监听端口 */
    private int serverPort = 8088;

    /** 注册中心地址 */
    private String registryAddress = "localhost:2181";

    /** 序列化方式 */
    private String serializer = "json";

    public int getServerPort() {
        return serverPort;
    }

    public void setServerPort(int serverPort) {
        this.serverPort = serverPort;
    }

    public String getRegistryAddress() {
        return registryAddress;
    }

    public void setRegistryAddress(String registryAddress) {
        this.registryAddress = registryAddress;
    }

    public String getSerializer() {
        return serializer;
    }

    public void setSerializer(String serializer) {
        this.serializer = serializer;
    }
}
