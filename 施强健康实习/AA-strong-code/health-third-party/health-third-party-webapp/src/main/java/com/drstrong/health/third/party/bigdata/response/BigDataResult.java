package com.drstrong.health.third.party.bigdata.response;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/01 15:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BigDataResult<T> implements Serializable {
    private static final long serialVersionUID = -3880598865452224623L;

    private Boolean success;

    private T data;

    private Class<T> claszz;

    public T getResult() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }
        return data;
    }
}
