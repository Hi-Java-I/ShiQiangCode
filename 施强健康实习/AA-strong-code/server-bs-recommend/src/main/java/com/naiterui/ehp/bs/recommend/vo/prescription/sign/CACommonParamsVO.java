/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Ldl 
 * @param <T>
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CACommonParamsVO<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CACommonParamsVO.class);

    private Long timestamp;// 时间戳
    private String signInfo;// 签名信息
    private Long bussNo;// 交易流水号
    @JsonProperty(value = "app_id")
    private String appId;// appid
    private T data;// base64格式
    @JsonProperty(value = "app_secret")
    private String appSecret;// app_secret

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public String getSignInfo() {
        return signInfo;
    }

    public void setSignInfo(String signInfo) {
        this.signInfo = signInfo;
    }

    public Long getBussNo() {
        return bussNo;
    }

    public void setBussNo(Long bussNo) {
        this.bussNo = bussNo;
    }


    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }


    @Override
    public String toString() {
        return "CACommonParamsVO [timestamp=" + timestamp + ", signInfo=" + signInfo + ", bussNo=" + bussNo + ", appId=" + appId + ", data=" + data
                + ", appSecret=" + appSecret + "]";
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

}
