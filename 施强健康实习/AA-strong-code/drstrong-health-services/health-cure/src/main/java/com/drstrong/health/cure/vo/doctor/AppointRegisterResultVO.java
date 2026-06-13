package com.drstrong.health.cure.vo.doctor;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription:  预约结果
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointRegisterResultVO implements Serializable {


    private static final long serialVersionUID = 8872598978592515448L;

    @ApiModelProperty("预约结果")
    private Boolean appointResult;
    @ApiModelProperty("预约结果描述")
    private String appointMessage;
    @ApiModelProperty("门诊就诊地点")
    private String visitLocation;
    @ApiModelProperty("预约凭证号/取号密码")
    private String appointmentTicketNumber;
    @ApiModelProperty("门诊就诊时间")
    private String visitTime;
    @ApiModelProperty("就诊序号")
    private String reserveNum;
    @ApiModelProperty("患者名称")
    private String patientName;
    @ApiModelProperty("医生名称")
    private String doctorName;
    @ApiModelProperty("就诊医院Id")
    private Long hospitalId;
    @ApiModelProperty("就诊医院")
    private String hospitalName;
    @ApiModelProperty("就诊科室")
    private String departmentName;
    @ApiModelProperty("黑名单内容")
    private String blacklistContent;
    @ApiModelProperty("就诊须知")
    private String medicalNotice;
    @ApiModelProperty("预约单ID")
    private Long reserveId;
}
