package com.drstrong.health.third.party.invoice.maycur.dto.response;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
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
public class MaycurInvoiceResult<T> implements Serializable {
    public static final String SUCCESS_CODE = "0";
    public static final String SUCCESS_MESSAGE_CODE = "SUCCESS";

    private static final long serialVersionUID = -5774211847638985931L;


    private Boolean success;

    private String messageCode;

    private String message;

    private T data;

    private Class<T> claszz;

    public T getResult() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }
        return data;
    }

    public boolean isSuccess() {
        return SUCCESS_MESSAGE_CODE.equals(getMessageCode());
    }

    public String getErrorMsg() {
        String errorMsg = CharSequenceUtil.EMPTY;
        if (!isSuccess()) {
            errorMsg = data.toString();
        }
        return errorMsg;
    }
}
