package com.dtp.aicodecreator.common;

import java.io.Serializable;
import com.dtp.aicodecreator.exception.ErrorCode;
import lombok.Data;

/**
 * 通用响应类
 * @param <T> 数据类型
 */
@Data
public class BaseResponse<T>  implements Serializable {
    //通用响应类
    private int code;
    private T data;
    private String message;

    /**
     * 构造函数
     * @param code 状态码
     * @param data 数据
     * @param message 信息
     */
    public BaseResponse(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    /**
     * 构造函数
     * @param code 状态码
     * @param data 数据
     */
    public BaseResponse(int code, T data) {
        this(code, data, "");
    }

    /**
     * 构造函数
     * @param errorCode 错误码
     */
    public BaseResponse(ErrorCode errorCode) {
        this(errorCode.getCode(), null, errorCode.getMessage());
    }
}
