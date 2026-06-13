package com.drstrong.health.third.party.face.tencent.dto.response;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 15:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TencentResult<T> implements Serializable {
    public static final String SUCCESS_CODE = "0";
    public static final String SUCCESS_MESSAGE = "成功";
    private static final long serialVersionUID = -8659026817749448349L;
    private String code;

    private String msg;

    private T result;

    private String transactionTime;

    private String bizSeqNo;

    private Class<T> claszz;

    public T getResult() {
        if (result instanceof JSONObject && null != claszz) {
            return ((JSONObject) result).toJavaObject(getClaszz());
        }

        return result;
    }

    public boolean isSuccess() {
        return SUCCESS_CODE.equals(getCode());
    }

    public static TencentResult<Void> success() {
        return new TencentResult<>(SUCCESS_CODE, SUCCESS_MESSAGE, null, "", "", Void.class);
    }
}
