package com.dtp.aicodecreator.common;

import com.dtp.aicodecreator.exception.ErrorCode;

/**
 * 统一返回结果工具类
 */
public class ResultUtils {


    /**
     * 成功
     *
     * @param data 数据
     * @param <T>  泛型
     * @return BaseResponse
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0, data, "ok");
    }

    /**
     * 失败
     *
     * @param errorCode 错误码
     * @return BaseResponse
     */
    public static BaseResponse<?> error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }

    /**
     * 失败
     *
     * @param errorCode 错误码
     * @param message   错误信息
     * @return BaseResponse
     */
    public static BaseResponse<?> error(ErrorCode errorCode, String message) {
        return new BaseResponse<>(errorCode.getCode(), message, null);
    }

    /**
     * 错误
     *
     * @param code    错误码
     * @param message 错误信息
     * @return BaseResponse
     */
    public static BaseResponse<?> error(int code, String message) {
        return new BaseResponse<>(code, message, null);
    }
}
