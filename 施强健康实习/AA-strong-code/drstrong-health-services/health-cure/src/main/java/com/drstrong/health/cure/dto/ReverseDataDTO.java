package com.drstrong.health.cure.dto;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/6/30
 */
@Data
public class ReverseDataDTO {

    @ApiModelProperty(value = "预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "协助类型：0：bd协助  1: 医生自主操作  未协助")
    private Integer helpType;
    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "患者ucID")
    private Long ucPatientId;
    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty(value = "预约就诊时间")
    private String reserveDate;

    @ApiModelProperty(value = "预约就诊年-月（字符串）")
    private String reserveDateStr;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

}
