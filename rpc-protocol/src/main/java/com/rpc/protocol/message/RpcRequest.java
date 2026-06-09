package com.rpc.protocol.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * RPC 请求体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 接口全限定名 */
    private String interfaceName;

    /** 方法名 */
    private String methodName;

    /** 参数类型列表 */
    private Class<?>[] paramTypes;

    /** 参数值列表 */
    private Object[] params;

    /** 服务版本号 */
    private String version;
}
