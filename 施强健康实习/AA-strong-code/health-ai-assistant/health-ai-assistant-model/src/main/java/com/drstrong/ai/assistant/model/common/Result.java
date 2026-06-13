package com.drstrong.ai.assistant.model.common;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应实体
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:36 2025/7/7
 * @description ：统一响应实体
 */
@Data
@NoArgsConstructor
public class Result<T> implements Serializable {

    private String code = "0";

    private String msg;

    private T data;

    private Boolean success;

    public Result(String code, String msg, T data, boolean success) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.success = success;
    }

    public static <T> Result<T> success() {
        return new Result<>("0", "", null, true);
    }

    public static <T> Result<T> success(T model) {
        return new Result<>( "0", "", model, true);
    }

    public static <T> Result<T> fail(T model) {
        return new Result<>( "5220", "", model, false);
    }

}
