package com.rpc.protocol.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * RPC 响应体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 请求 ID（关联到对应的请求） */
    private long requestId;

    /** 返回结果 */
    private Object result;

    /** 异常信息 */
    private Throwable error;

    @JsonIgnore
    public boolean isSuccess() {
        return error == null;
    }
}
