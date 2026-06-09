package com.rpc.common.exception;

public class RpcException extends RuntimeException {

    private final RpcError error;

    public RpcException(RpcError error) {
        super(error.getMessage());
        this.error = error;
    }

    public RpcException(RpcError error, String detail) {
        super(error.getMessage() + ": " + detail);
        this.error = error;
    }

    public RpcException(RpcError error, Throwable cause) {
        super(error.getMessage(), cause);
        this.error = error;
    }

    public RpcError getError() {
        return error;
    }
}
