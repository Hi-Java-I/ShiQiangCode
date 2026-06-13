package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
public class InitValidCaseRecordDTO {

    @ApiModelProperty(value = "权限字段校验")
    private String permission;

    @ApiModelProperty(value = "是否执行更新")
    private Integer updateFlag;

    @ApiModelProperty(value = "是否处理有效病例")
    private Integer handleValidCaseRecordFlag;

    @ApiModelProperty(value = "是否处理修复原始用药周期数据")
    private Integer handleRepairMedicationCycleFlag;

    @ApiModelProperty(value = "日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minDate;

    @ApiModelProperty(value = "医生ucIds")
    private List<Long> ucDoctorIds;

    @ApiModelProperty(value = "患者ucIds")
    private List<Long> ucPatientIds;

    @ApiModelProperty(value = "处方编号")
    private List<String> serialNumbers;

}
