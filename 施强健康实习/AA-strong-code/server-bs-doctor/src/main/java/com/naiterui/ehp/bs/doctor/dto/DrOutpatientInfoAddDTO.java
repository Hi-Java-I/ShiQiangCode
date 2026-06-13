package com.naiterui.ehp.bs.doctor.dto;

import com.naiterui.ehp.bp.domain.Doctor;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
public class DrOutpatientInfoAddDTO {

    @ApiModelProperty("坐诊机构ID 编辑时才需要")
    @NotNull(message = "坐诊机构ID  编辑时才需要")
    private Long hospitalId;

    @ApiModelProperty("医院简称")
    @NotNull(message = "医院简称")
    private String simpleHospitalName;

    @ApiModelProperty("医生用户中心ID")
    @NotNull(message = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生用户中心ID")
    private Integer ucRole;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    private Doctor doctor;

}