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
 * 复诊患者信息
 *
 * @author zhangzhenwu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconsultPatientInfoVO {

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("就诊时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date consultTime;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("'医生姓名'")
    private String doctorName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("1-线上复诊，2-线下复诊")
    private Integer businessType;

    @ApiModelProperty("1-复诊且开方，2-复诊无开方，3-有效复诊，4-无效复诊")
    private Integer consultType;
    @ApiModelProperty("预约单Id")
    private Long reserveId;
    @ApiModelProperty("预约时间")
    private String reserveDate;
    @ApiModelProperty("预约单号")
    private String reserveSn;
    @ApiModelProperty("核销源业务id")
    private String sourceBusinessId;
    @ApiModelProperty("复诊行为类型")
    private String sourceBusinessType;
    @ApiModelProperty("复诊行为类型名称")
    private String sourceBusinessTypeName;

    @ApiModelProperty("复诊时间")
    private String createdAt;
    @ApiModelProperty("后续复诊时间")
    private String followUpReserveDates;
    @ApiModelProperty("处方Id")
    private Long instanceId;
    @ApiModelProperty("处方类型")
    private Integer instanceType;
    @ApiModelProperty("关联父编号")
    private String parentSn;
    @ApiModelProperty("预约表创建人的角色")
    private Integer createdAccountType;
}
