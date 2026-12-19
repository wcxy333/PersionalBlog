package com.hctits.common.api;

/**
 * 统一业务状态码。
 */
public enum ResultCode {

    SUCCESS(0, "success", 200),
    PARAM_ERROR(40000, "参数错误", 400),
    NOT_FOUND(40400, "资源不存在", 404),
    SYSTEM_ERROR(50000, "系统异常，请稍后重试", 500);

    private final int code;
    private final String message;
    private final int httpStatus;

    ResultCode(int code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
