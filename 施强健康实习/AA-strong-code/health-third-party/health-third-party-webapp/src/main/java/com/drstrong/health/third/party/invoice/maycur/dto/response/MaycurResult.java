package com.drstrong.health.third.party.invoice.maycur.dto.response;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/07 15:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaycurResult<T> implements Serializable {
    public static final String SUCCESS_CODE = "0";
    public static final String SUCCESS_MESSAGE = "成功";
    private static final long serialVersionUID = -2255573429724123741L;

    private String code;

    private String bizCode;

    private String message;

    private T data;

    private String linkDetail;

    private String nonBizError;

    private Class<T> claszz;

    public T getResult() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }
        return data;
    }

    public boolean isSuccess() {
        return SUCCESS_CODE.equals(getCode());
    }

    public static MaycurResult<Void> success() {
        return new MaycurResult<>(SUCCESS_CODE, null, SUCCESS_MESSAGE, null, "", "", Void.class);
    }
}
