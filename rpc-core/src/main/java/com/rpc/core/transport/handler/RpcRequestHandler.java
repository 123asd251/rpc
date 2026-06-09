package com.rpc.core.transport.handler;

import com.rpc.common.exception.RpcError;
import com.rpc.common.exception.RpcException;
import com.rpc.core.registry.DefaultServiceRegistry;
import com.rpc.protocol.message.*;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * RPC 请求处理器（服务端）
 * 接收 Consumer 的 RPC 请求，通过反射调用本地服务，返回结果
 */
public class RpcRequestHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private static final Logger log = LoggerFactory.getLogger(RpcRequestHandler.class);

    private final DefaultServiceRegistry serviceRegistry;

    public RpcRequestHandler(DefaultServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage rpcMessage) {
        RpcResponse rpcResponse = new RpcResponse();
        rpcResponse.setRequestId(rpcMessage.getRequestId());

        try {
            // 1. 解析请求
            RpcRequest rpcRequest = (RpcRequest) rpcMessage.getBody();
            log.info("收到RPC请求: {}#{}, requestId={}",
                    rpcRequest.getInterfaceName(), rpcRequest.getMethodName(), rpcMessage.getRequestId());

            // 2. 查找服务实例
            Object service = serviceRegistry.getService(rpcRequest.getInterfaceName());

            // 3. 反射调用目标方法
            Method method = service.getClass().getMethod(rpcRequest.getMethodName(), rpcRequest.getParamTypes());
            Object result = method.invoke(service, rpcRequest.getParams());

            // 4. 封装响应
            rpcResponse.setResult(result);
            rpcResponse.setError(null);
            log.info("RPC调用成功: {}#{}, result={}", rpcRequest.getInterfaceName(), rpcRequest.getMethodName(), result);
        } catch (Exception e) {
            log.error("RPC调用失败", e);
            rpcResponse.setError(new RpcException(RpcError.SERVICE_INVOCATION_FAILURE, e));
        }

        // 5. 发送响应
        RpcMessage responseMessage = RpcMessage.builder()
                .magicNumber(RpcMessage.MAGIC_NUMBER)
                .version((byte) 1)
                .serializerType(rpcMessage.getSerializerType())
                .messageType(MessageType.RESPONSE.getCode())
                .requestId(rpcMessage.getRequestId())
                .body(rpcResponse)
                .build();

        ctx.writeAndFlush(responseMessage);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("RPC请求处理器异常", cause);
        ctx.close();
    }
}
