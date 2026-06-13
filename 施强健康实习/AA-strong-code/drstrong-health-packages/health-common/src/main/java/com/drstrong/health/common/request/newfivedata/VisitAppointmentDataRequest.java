package com.drstrong.health.common.request.newfivedata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author cjh
 * @date 2024/11/19$ 14:46$
 * @description:
 */
@Data
@ApiModel("复诊数据request")
public class VisitAppointmentDataRequest extends DataComponentRequest{
    @ApiModelProperty("1-复诊确认数 2-预约线上复诊数 3-预约门诊复诊数")
    private Integer revisitType;
}
