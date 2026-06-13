package com.drstrong.health.cure.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @description GiftConsultTimesReq
 * @author huangpeng
 * @since 2025/10/29
 */
@ApiModel("医生赠送IM咨询次数请求对象")
@Data
public class GiftConsultTimesReq implements Serializable {

    @ApiModelProperty("问诊ID")
    @NotNull(message = "问诊ID不能为null")
    private Long consultId;

    @ApiModelProperty("赠送次数")
    @NotNull(message = "赠送次数不能为null")
    private Integer giftTimes = 2;

    @ApiModelProperty("赠送时长(单位/小时)")
    private Integer giftDuration = 24;

}
