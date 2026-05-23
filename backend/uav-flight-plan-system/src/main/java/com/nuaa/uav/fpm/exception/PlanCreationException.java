package com.nuaa.uav.fpm.exception;

public class PlanCreationException extends RuntimeException {

    private final Integer code;
    private final Object data;

    public PlanCreationException(Integer code, String message, Object data) {
        super(message);
        this.code = code;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public Object getData() {
        return data;
    }
}