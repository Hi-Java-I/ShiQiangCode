package com.drstrong.health.message.ai.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIResult<T> {
    public static final Integer SUCCESS_CODE = 0;
    public static final String SUCCESS_MESSAGE = "成功";
    private Integer code;

    private Boolean success;

    private T data;

    private String message;

    private Class<T> claszz;

    public T getData() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }

        return data;
    }

    public boolean isSuccess() {
        return SUCCESS_CODE.equals(getCode());
    }

}
