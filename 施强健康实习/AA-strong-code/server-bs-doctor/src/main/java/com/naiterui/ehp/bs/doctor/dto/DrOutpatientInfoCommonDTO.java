package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Accessors(chain = true)
public class DrOutpatientInfoCommonDTO {

    @ApiModelProperty("坐诊机构ID")
//    @NotNull(message = "坐诊机构ID 不能为空")
    private Long drOutpatientInfoId;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId 不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("医生用户中心ID")
    private Integer ucRole;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("医生Ids")
    private List<Long> doctorIds;

}