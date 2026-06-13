package com.drstrong.health.third.party.supplier.zb.dto.response;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.URLUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.model.deposit.DepositOrder;
import com.drstrong.health.third.party.model.deposit.DepositPrescription;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZbResult<T> implements Serializable {
    private static final long serialVersionUID = -6472966299023479171L;
    public static final String SUCCESS_CODE = "OK";
    public static final String SUCCESS_RETCODE = "999";
    /** 结果[OK成功，false 失败] */
    private String result;
    /** 失败错误码 */
    private String errorCode;
    /** 失败详细信息 */
    private String errorDescription;
    /**
     * 999 表示成功,其他失败
     */
    private String retcode;

    private T body;

    private List<T> bodyList;

    private Class<T> claszz;

    public T getBody() {
        if (body instanceof JSONObject && null != claszz) {
            return ((JSONObject) body).toJavaObject(getClaszz());
        }

        return body;
    }

    public List<T> getBodyList() {
        if (CollUtil.isNotEmpty(bodyList)) {
            return bodyList;
        }

        if (body instanceof JSONArray && null != claszz) {
            return ((JSONArray) body).toJavaList(getClaszz());
        }
        return Lists.newArrayList();
    }

    public boolean isSuccess() {
        return SUCCESS_CODE.equalsIgnoreCase(getResult());
    }

    public static ZbResult<Void> success() {
        return new ZbResult<>(SUCCESS_CODE, SUCCESS_CODE, SUCCESS_CODE, null, null, null, Void.class);
    }
}
