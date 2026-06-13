package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 最新一次用药周期
 *
 * @author zws
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecomMaxEndTimeVO implements Serializable {
    private static final long serialVersionUID = 8459048606671553768L;
    public static final Integer CHINESE_TYPE = 2;
    public static final Integer WEST_TYPE = 1;

    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;
    @ApiModelProperty("医生ID")
    private Long doctorId;
    @ApiModelProperty("患者ID")
    private Long patientId;
    @ApiModelProperty(value = "用药结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxEndTime;
    @ApiModelProperty(value = "处方id")
    private Long recomId;
    @ApiModelProperty(value = "用药周期")
    private Integer medicineCycle;
}
