package com.dtp.aicodecreator.exception;

import lombok.Getter;

@Getter
/**
 * 自定义业务异常类，继承自RuntimeException
 * 用于处理业务逻辑中的异常情况
 */
public class BusinessException extends RuntimeException {

    private final int code;    // 错误码

    /**
     * 构造方法1：通过错误码对象创建异常
     *
     * @param errorCode 错误码对象，包含错误码和错误信息
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * 构造方法2：通过自定义错误码和错误信息创建异常
     *
     * @param code    错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {

        super(message);
        this.code = code;

    }

    /**
     * 构造方法3：通过错误码对象和错误信息创建异常
     *
     * @param errorCode 错误码对象，包含错误码和错误信息
     * @param message   自定义错误信息
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }
}
