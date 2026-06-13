package com.drstrong.health.third.party.letao.request;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/20 10:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeTaoResult<T> {
    public static final Integer SUCCESS_CODE = 200;
    public static final String SUCCESS_MESSAGE = "成功";
    private Integer code;

    private String message;

    private T data;

    private List<T> dataList;

    private Class<T> claszz;

    public T getData() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }

        return data;
    }

    public List<T> getDataList() {
        if (CollUtil.isNotEmpty(dataList)) {
            return dataList;
        }

        if (data instanceof JSONArray && null != claszz) {
            return ((JSONArray) data).toJavaList(getClaszz());
        }
        return Lists.newArrayList();
    }

    public boolean isSuccess() {
        return SUCCESS_CODE.equals(getCode());
    }

    public static LinLongResult<Void> success() {
        return new LinLongResult<>(SUCCESS_CODE, SUCCESS_MESSAGE, null, null, Void.class);
    }
}
