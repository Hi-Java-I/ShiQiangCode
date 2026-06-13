package com.drstrong.health.common.dto.medicationcycle;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 查询用药计划入参
 * @author wuheng
 */
@Data
public class MedicationCycleQueryDTO implements Serializable {
    private static final long serialVersionUID = 1176925472178600240L;


    @ApiModelProperty(value = "uc医生ID")
    private List<Long> ucDoctorId;

    @ApiModelProperty(value = "患者ucID")
    private List<Long> ucPatientId;

    @ApiModelProperty(value = "签收状态 是否生效：0-未生效 1-生效（签收）")
    private Integer medicationCycleStatus;

    @ApiModelProperty("1 线上2 线下")
    private Integer prescriptionOnline;

    @ApiModelProperty("skuCodes")
    private List<String> skuCodes;

    @ApiModelProperty("skuNames")
    private List<String> skuNames;

    @ApiModelProperty("医生加入项目时间")
    private Date joinTime;

    @ApiModelProperty("项目结束时间")
    private Date projectEndTime;


}
