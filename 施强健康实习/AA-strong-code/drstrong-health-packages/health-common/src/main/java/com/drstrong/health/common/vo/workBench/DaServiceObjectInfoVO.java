package com.drstrong.health.common.vo.workBench;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zzw
 */
@Data
@ApiModel("医助服务数据")
public class DaServiceObjectInfoVO {

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者ucid")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("服务人ID")
    private Long businessId;

    @ApiModelProperty("服务人姓名")
    private String businessName;

    @ApiModelProperty("服务人类型，1-BD，2-健管")
    private Integer businessType;

    @ApiModelProperty("服务时间")
    @JsonFormat(pattern = DateUtil.DATE_FORMAT, timezone = "GMT+8")
    private Date serverTime;

    @ApiModelProperty("服务类型，1-拜访，2-陪诊，3-私聊小结，4-工单")
    private Integer serverType;

    @ApiModelProperty("服务id，来源于相应服务源表的id")
    private String serverId;

    @ApiModelProperty("工单业务类型，来源于workorder_info表的business_type")
    private Integer workOrderType;

}
