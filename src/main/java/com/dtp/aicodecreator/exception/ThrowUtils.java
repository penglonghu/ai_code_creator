package com.dtp.aicodecreator.exception;

public class ThrowUtils {

    /**
     * 如果给定的条件为真，则抛出指定的 RuntimeException。
     *
     * @param condition        要检查的条件
     * @param runtimeException 如果条件为真，则抛出的异常
     */
    public static void throwIf(boolean condition, RuntimeException runtimeException) {
        if (condition) {
            throw runtimeException;
        }
    }

    /**
     * 如果条件为真，则抛出带有给定 ErrorCode 的 BusinessException。
     *
     * @param condition 要检查的条件
     * @param errorCode BusinessException 的错误代码
     */
    public static void throwIf(boolean condition, ErrorCode errorCode) {
        if (condition) {
            throwIf(condition, new BusinessException(errorCode));
        }
    }


    /**
     * 如果条件为真，则抛出带有给定错误码和错误消息的 BusinessException。
     *
     * @param condition 要检查的条件
     * @param errorCode BusinessException 的错误码
     * @param message   BusinessException 的错误消息
     */
    public static void throwIf(boolean condition, ErrorCode errorCode, String message) {
        if (condition) {
            throwIf(condition, new BusinessException(errorCode, message));
        }
    }
}