package com.drstrong.health.third.party.model.digitalmarketing.common.response;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/3/26 9:44
 * @ClassName: DigitalMarketResult
 * @Description : 通用三方返回类（符合健康之路和慧医道）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("通用三方返回类（符合健康之路和慧医道）")
public class DigitalMarketResult<T> {

    public static final String SUCCESS_CODE = "200";

    public static final String SUCCESS_MESSAGE = "success";

    public static final String SIGN_ERROR = "401";

    private Integer Code;

    private String Message;

    private String resultStatus;

    private String reason;

    private T data;

    private Class<T> claszz;

    public T getData() {
        if (data instanceof JSONObject && null != claszz) {
            return ((JSONObject) data).toJavaObject(getClaszz());
        }

        return data;
    }
}
