package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 扫码判定mq实体类
 * @Author: zsy
 * @Date: 2025/1/23 11:02
 */
@Data
public class ScanCodeRewardMqMsg extends BaseMessage {
    /**
     * 绑定源类型：2-处方，3-门诊病历
     */
    @ApiModelProperty("业务类型：2-处方，3-门诊病历")
    private Integer businessType;

    /**
     * 源业务id：处方id，门诊病历id
     */
    @ApiModelProperty("业务id：处方id，门诊病历id")
    private String businessId;
}
