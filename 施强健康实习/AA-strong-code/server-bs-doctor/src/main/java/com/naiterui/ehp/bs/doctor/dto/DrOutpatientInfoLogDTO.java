package com.naiterui.ehp.bs.doctor.dto;

import com.naiterui.ehp.bp.domain.Doctor;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/7/30 15:23
 */
@Data
public class DrOutpatientInfoLogDTO {

    @ApiModelProperty("坐诊机构ID 编辑时才需要")
    @NotNull(message = "坐诊机构ID  编辑时才需要")
    private Long hospitalId;

    @ApiModelProperty("坐诊机构ID 编辑时才需要")
    @NotNull(message = "坐诊机构ID  编辑时才需要")
    private String simpleHospitalName;

    @ApiModelProperty("医生用户中心ID")
    @NotNull(message = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生用户中心ID")
    private Integer ucRole;

    @ApiModelProperty("操作人")
    private String operationBy;

    @ApiModelProperty("时间戳")
    private Long timestamp;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    private Doctor doctor;

    private String operation;

    private Long drOutpatientInfoId;
}
