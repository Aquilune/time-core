package com.timecore.common.exception;

import com.timecore.common.constant.CommonConstants;

public enum ErrorCode {
    BAD_REQUEST(CommonConstants.StatusCode.BAD_REQUEST, "请求参数不正确"),
    NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "资源不存在"),
    SCHEDULE_NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "日程不存在"),
    INTERNAL_ERROR(CommonConstants.StatusCode.SERVER_ERROR, "系统繁忙，请稍后重试");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
