package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author huangpeng
 * @description CureReserveBacklogVO
 * @since 2025/8/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者工作台复诊提醒待办VO对象")
public class CureReserveBacklogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("待办类型:3-复诊预约,4-复诊提醒")
    private Integer businessType;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    /**
     *  就诊人详情
     */
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty("复诊预约id")
    private Long revisitId;

    @ApiModelProperty("复诊方式类型:1-线上问诊,2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("预约状态")
    private Integer reserveState;

    @ApiModelProperty("预约日期")
    private String reserveDateStr;

    @ApiModelProperty("预约日期")
    private Date reserveDate;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;
}
