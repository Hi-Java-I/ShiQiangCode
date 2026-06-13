package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/8
 */
@Data
@ApiModel("通话前保存通话业务信息Request")
public class CallRecordSaveRequest {

    @ApiModelProperty(value = "医生Id", required = false)
    private Long doctorId;

    @ApiModelProperty(value = "被叫方用户中心id", required = false)
    private Long calleeUcUserId;

    @ApiModelProperty(value = "被叫方类型：1患者、2医生、3销售bd、4医生助手", required = true)
    @NotNull(message = "被叫方类型不能为空")
    private Integer calleeType;

    @ApiModelProperty(value = "工单IDS", required = false)
    private List<Long> workOrderIds;

    @ApiModelProperty(value = "业务类型",required = false)
    private Integer businessType;

    @ApiModelProperty(value = "拨打的手机号",required = false)
    private String phone;
}
