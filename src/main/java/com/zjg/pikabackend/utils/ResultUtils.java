package com.zjg.pikabackend.utils;

import com.zjg.pikabackend.common.BaseResponse;
import com.zjg.pikabackend.common.ErrorCode;


public class ResultUtils {

    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0, data, "ok");
    }

    public static <T> BaseResponse<T> success(T data, String description) {
        return new BaseResponse<>(0, data, "ok", description);
    }

    public static BaseResponse error(ErrorCode errorCode, String description) {
        return new BaseResponse<>(errorCode.getCode(), null, errorCode.getMessage(), description);
    }

    public static BaseResponse error(int code, String message, String description) {
        return new BaseResponse<>(code, null, message, description);
    }
}
