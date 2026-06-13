package com.drstrong.health.third.party.push.getui.dto;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeTuiResult<T> {
    public static final Integer SUCCESS_CODE = 0;
    public static final String SUCCESS_MESSAGE = "成功";
    public static final Integer FAIL_CODE = 1;
    public static final String FAIL_MESSAGE = "失败";
    private Integer code;

    private String msg;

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

    public static GeTuiResult<Void> success() {
        return new GeTuiResult<>(SUCCESS_CODE, SUCCESS_MESSAGE, null, null, Void.class);
    }

    public static GeTuiResult<Void> fail() {
        return new GeTuiResult<>(FAIL_CODE, FAIL_MESSAGE, null, null, Void.class);
    }

    public static GeTuiResult<Void> fail(String msg) {
        return new GeTuiResult<>(FAIL_CODE, msg, null, null, Void.class);
    }
}
