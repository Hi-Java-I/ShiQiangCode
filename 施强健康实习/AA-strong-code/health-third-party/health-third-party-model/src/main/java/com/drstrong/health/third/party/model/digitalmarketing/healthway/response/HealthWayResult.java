package com.drstrong.health.third.party.model.digitalmarketing.healthway.response;

import com.drstrong.health.third.party.model.digitalmarketing.healthway.enums.HealthWayStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HealthWayResult {

    /**
     * @see HealthWayStatusEnum
     */
    @ApiModelProperty("返回code HealthWayStatusEnum")
    private String code;

    @ApiModelProperty("为二次握手的详细说明")
    private String message;

    @ApiModelProperty("用户的姓名")
    private String userName;

    @ApiModelProperty("用户的手机号")
    private String tel;

    @ApiModelProperty("用户的性别(1男,2女)")
    private String sex;

    @ApiModelProperty("身份证号码")
    private String cardNo;

    public static HealthWayResult fail(String code, String message) {
        return new HealthWayResult(code, message, null, null, null, null);
    }

    public static HealthWayResult success(String code, String message, String userName, String tel, String sex, String cardNo) {
        return new HealthWayResult(code, message, userName, tel, sex, cardNo);
    }
}
