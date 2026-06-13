/*
 * Copyright (c) 2019-2021 Gengwei Zheng(herodotus@aliyun.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Project Name: eurynome-cloud
 * Module Name: eurynome-cloud-common
 * File Name: Result.java
 * Author: gengwei.zheng
 * Date: 2021/05/07 11:28:07
 */

package com.drstrong.health.common.model;


import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.MoreObjects;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.*;

/**
 * <p>Description: 统一响应实体 </p>
 *
 * @author : gengwei.zheng
 * @date : 2020/2/29 14:50
 */
@ApiModel(description = "统一响应实体")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = -2186263261028826002L;

    public Result(String code, String msg, T data, boolean success) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.success = success;
    }

    public Result(String code, String msg, T data, boolean success, Popup popup) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.success = success;
        this.popup = popup;
    }

    @ApiModelProperty(value = "0表示操作成功，否则表示操作失败")
    private String code = "0";

    @ApiModelProperty(value = "操作成功或失败后的提示信息")
    private String msg;

    @ApiModelProperty(value = "数据内容")
    private T data;


    @ApiModelProperty(value = "弹窗信息")
    private Popup popup;


    //@ApiModelProperty(value = "错误堆栈信息")
    private Throwable error;

    private boolean success;

    //@ApiModelProperty(value = "响应时间戳")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timestamp = new Date();

    public Result() {
        super();
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }


    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }


    public Popup getPopup() {
        return popup;
    }

    public void setPopup(Popup popup) {
        this.popup = popup;
    }


    public static <T> Result<T> success(IBaseResult resultStatus) {
        return of(null, resultStatus.getCode(), resultStatus.getMessage(), true);
    }

    public static <T> Result<T> success(String msg) {
        return of(null, ResultStatus.SUCCESS.getCode(), msg, true);
    }

    public static <T> Result<T> success(T model, String msg) {
        return of(model, ResultStatus.SUCCESS.getCode(), msg, true);
    }

    public static <T> Result<T> success(T model) {
        return of(model, ResultStatus.SUCCESS.getCode(), "", true);
    }

    public static <T> Result<T> success() {
        return of(null, ResultStatus.SUCCESS.getCode(), ResultStatus.SUCCESS.getMessage(), true);
    }

    public static <T> Result<T> success(T model, String code, String msg) {
        return of(model, code, msg, true);
    }

    public static <T> Result<T> failed(String msg) {
        return of(null, ResultStatus.ERROR.getCode(), msg, false);
    }

    public static <T> Result<T> failed(IBaseResult resultStatus) {
        return of(null, resultStatus.getCode(), resultStatus.getMessage(), false);
    }

    public static <T> Result<T> failed(IBaseResult resultStatus, Popup popup) {
        return of(null, resultStatus.getCode(), resultStatus.getMessage(), false, popup);
    }

    public static <T> Result<T> failed(IBaseResult resultStatus, Integer isPopup, List<String> buttonNames) {
        return of(null, resultStatus.getCode(), resultStatus.getMessage(), false, new Popup(isPopup, buttonNames.size(), buttonNames));
    }

    public static <T> Result<T> failed(BusinessException ex) {
        return of(null, ex.getCode(), ex.getMessage(), false);
    }

    public static <T> Result<T> failed(T model, String msg) {
        return of(model, ResultStatus.ERROR.getCode(), msg, false);
    }

    public static <T> Result<T> failed(T model) {
        return of(model, ResultStatus.ERROR.getCode(), "", false);
    }

    public static <T> Result<T> of(T datas, String code, String msg, boolean success) {
        return new Result<>(code, msg, datas, success);
    }

    public static <T> Result<T> of(T datas, String code, String msg, boolean success, Popup popup) {
        return new Result<>(code, msg, datas, success, popup);
    }

    public Result<T> code(String code) {
        this.code = code;
        return this;
    }

    public Result<T> message(String msg) {
        this.msg = msg;
        return this;
    }

    public Result<T> data(T data) {
        this.data = data;
        return this;
    }

    public Result<T> type(ResultStatus resultStatus) {
        this.code = resultStatus.getCode();
        this.msg = resultStatus.getMessage();
        return this;
    }

    public Result<T> error(Throwable error) {
        this.error = error;
        return this;
    }

    public boolean isSuccess() {
        return success;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("code", code)
                .add("msg", msg)
                .add("data", data)
                .add("error", error)
                .add("timestamp", timestamp)
                .toString();
    }

    public Map<String, Object> toModel() {
        Map<String, Object> result = new HashMap<>(8);
        result.put("code", code);
        result.put("msg", msg);
        result.put("data", data);
        result.put("error", error);
        result.put("timestamp", timestamp);
        return result;
    }


    public static final String POPUP_OK = "确定";
    public static final String POPUP_CALCEL = "取消";
    public static final String POPUP_I_GET_IT = "我知道了";
    public static final String POPUP_GET_IT = "知道了";
    public static final String POPUP_RETURN = "返回";


    public static final int POPUP_TYPE_NO = 0;
    public static final int POPUP_TYPE_BUTTON = 1;
    public static final int POPUP_TYPE_TOAST = 2;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Popup{

        @ApiModelProperty(value = "0-不弹窗 1-弹窗 2-toast提示")
        private Integer isPopup = 0;

        @ApiModelProperty(value = "按钮数量")
        private Integer buttonNums;

        @ApiModelProperty(value = "按钮列表")
        private List<String> buttonNameList;

    }

}
