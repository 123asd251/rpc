package com.rpc.core.proxy;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import com.rpc.common.factory.SingletonFactory;
import com.rpc.common.util.ServiceUtils;
import com.rpc.core.loadbalance.LoadBalance;
import com.rpc.core.loadbalance.RandomLoadBalance;
import com.rpc.core.registry.DefaultServiceDiscovery;
import com.rpc.core.transport.NettyClient;
import com.rpc.protocol.message.RpcRequest;
import com.rpc.protocol.message.RpcResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * RPC 客户端动态代理
 * 拦截接口方法调用，封装为 RPC 请求并发送到服务端
 */
public class RpcClientProxy implements InvocationHandler {

    private static final Logger log = LoggerFactory.getLogger(RpcClientProxy.class);

    private final DefaultServiceDiscovery serviceDiscovery;
    private final LoadBalance loadBalance;
    private final NettyClient nettyClient;

    public RpcClientProxy() {
        this.serviceDiscovery = new DefaultServiceDiscovery();
        this.loadBalance = new RandomLoadBalance();
        this.nettyClient = new NettyClient();
    }

    /**
     * 创建代理对象
     */
    @SuppressWarnings("unchecked")
    public <T> T getProxy(Class<T> clazz) {
        return (T) Proxy.newProxyInstance(
                clazz.getClassLoader(),
                new Class<?>[]{clazz},
                this
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 跳过 Object 的方法（toString, hashCode, equals）
        if (method.getDeclaringClass() == Object.class) {
            return method.invoke(this, args);
        }

        log.info("RPC调用: {}#{}", method.getDeclaringClass().getName(), method.getName());

        // 1. 构造请求
        RpcRequest rpcRequest = RpcRequest.builder()
                .interfaceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .paramTypes(method.getParameterTypes())
                .params(args)
                .version("1.0.0")
                .build();

        // 2. 服务发现
        String serviceKey = ServiceUtils.buildServiceKey(
                method.getDeclaringClass().getName(), "1.0.0");
        InetSocketAddress address = serviceDiscovery.lookupService(serviceKey);

        // 3. 发送请求
        CompletableFuture<RpcResponse> future = nettyClient.sendRequest(rpcRequest, address);

        // 4. 等待响应
        RpcResponse rpcResponse = future.get(30, TimeUnit.SECONDS);

        // 5. 处理结果
        if (rpcResponse.isSuccess()) {
            return rpcResponse.getResult();
        } else {
            log.error("RPC调用失败: {}#{}, error={}",
                    method.getDeclaringClass().getName(), method.getName(), rpcResponse.getError());
            throw new RpcException(RpcError.SERVICE_INVOCATION_FAILURE, rpcResponse.getError());
        }
    }
}
