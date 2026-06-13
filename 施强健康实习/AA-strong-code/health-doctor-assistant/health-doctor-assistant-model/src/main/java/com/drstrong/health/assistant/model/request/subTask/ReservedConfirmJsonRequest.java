package com.drstrong.health.assistant.model.request.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ReservedConfirmJsonRequest {

    @ApiModelProperty(value = "是否取消 无需复诊")
    private Boolean isCancel;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "备注")
    private String remark="{\"isCancel\":false,\"remark\":\"CS CS\",\"reserveDate\":1720166354447,\"reserveDateDetail\":2,\"revisitType\":1}";
}
