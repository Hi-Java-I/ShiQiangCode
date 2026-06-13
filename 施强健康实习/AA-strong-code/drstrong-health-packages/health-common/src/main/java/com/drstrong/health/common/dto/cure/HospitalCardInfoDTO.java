package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/20 15:13
 */
@Data
public class HospitalCardInfoDTO {
    @ApiModelProperty(value = "就诊卡号")
    private String visitCardNumber;
    @ApiModelProperty(value = "就诊卡类型")
    private String visitCardType;
}
