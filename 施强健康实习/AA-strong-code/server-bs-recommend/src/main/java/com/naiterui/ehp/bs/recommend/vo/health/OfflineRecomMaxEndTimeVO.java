package com.naiterui.ehp.bs.recommend.vo.health;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRecomMaxEndTimeVO {
    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;
    @ApiModelProperty(value = "用药结束时间")
    private Date maxEndTime;
}
