package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 获取号源信息请求
 *
 * @Author: zsy
 * @Date: 2024/12/5 11:43
 */
@Data
public class HospitalNumberSourceRequest extends HospitalBaseRequest {
    @ApiModelProperty(value = "排班ID")
    private String shiftScheduleId;
}
