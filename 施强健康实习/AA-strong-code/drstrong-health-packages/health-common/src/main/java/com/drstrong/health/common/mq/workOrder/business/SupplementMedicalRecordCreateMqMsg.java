package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 补充诊疗记录工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SupplementMedicalRecordCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty(value = "扫码时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date scanTime;

}
