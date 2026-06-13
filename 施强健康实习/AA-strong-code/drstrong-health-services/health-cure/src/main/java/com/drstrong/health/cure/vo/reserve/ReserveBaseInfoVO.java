package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/6
 */
@Data
public class ReserveBaseInfoVO {

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "医生老ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者名称")
    private String patientName;

    @ApiModelProperty(value = "患者电话号码")
    private String patientPhone;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    @ApiModelProperty(value = "部门Id")
    private Integer departmentId;

    @ApiModelProperty(value = "预约时间列表")
    private List<Long> reserveDateList;

    private String consultationTime;

    private Integer registerLimit;

    private  Integer registerFlag;
}
