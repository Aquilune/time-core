package com.timecore.common.exception;

import com.timecore.common.constant.CommonConstants;
import lombok.Getter;

@Getter
public enum ErrorCode {
    BAD_REQUEST(CommonConstants.StatusCode.BAD_REQUEST, "请求参数不正确"),
    NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "资源不存在"),
    SCHEDULE_NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "日程不存在"),
    DAILY_TASK_NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "每日任务不存在"),
    REMINDER_MESSAGE_NOT_FOUND(CommonConstants.StatusCode.NOT_FOUND, "提醒消息不存在"),
    INTERNAL_ERROR(CommonConstants.StatusCode.SERVER_ERROR, "系统繁忙，请稍后重试");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
