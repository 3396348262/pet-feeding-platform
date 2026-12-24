package com.lisenhang.petfeeding.common;

/** 业务异常：Service 层主动抛出，由全局异常处理器转成统一响应。 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
