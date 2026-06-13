package com.drstrong.health.common.vo.workBench;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;


/**
 * 复诊预约患者信息
 *
 * @author zhangzhenwu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitAppointmentPatientInfoVO {

    private Long id;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("预约时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date reserveDate;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;
    @ApiModelProperty("预约单Id")
    private Long reserveId;

}
