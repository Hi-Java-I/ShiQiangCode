package com.drstrong.health.cure.vo.reserve;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/5
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReserveQueryPopWindowInfoVO {

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("业务id（预约单ID）")
    private String businessId;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("预约单时间")
    private Date reserveDate;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("时间限制")
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    private Date limitTime;

}
