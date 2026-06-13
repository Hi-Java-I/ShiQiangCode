package com.drstrong.health.common.request.newfivedata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zzw
 */
@Data
@ApiModel("复诊数据request")
public class VisitAppointmentRequest extends DataComponentRequest{

    @ApiModelProperty("1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("1-复诊且开方，2-复诊无开方，3-有效复诊，4-无效复诊")
    private Integer revisitPreType;
}
