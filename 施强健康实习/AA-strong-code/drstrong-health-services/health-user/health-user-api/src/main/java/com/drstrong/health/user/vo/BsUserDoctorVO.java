package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/5/24
 */
@Data
@ApiModel
public class BsUserDoctorVO {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("医药代表ID")
    private Long businessId;

    @ApiModelProperty("医药代表用户中心ID")
    private Long bdUcId;

    @ApiModelProperty("医药代表 erpId")
    private String erpId;

    @ApiModelProperty("医药代表所在大区名")
    private String areaName;

    @ApiModelProperty("医药代表所在大区Id")
    private Integer areaId;

    @ApiModelProperty("医药代表所在部门名")
    private String deptName;

    @ApiModelProperty("医药代表所在部门Id")
    private Integer deptId;

    @ApiModelProperty("医药代表名称")
    private String bdName;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("状态0:正常，1:禁用，2删除")
    private Integer udStatus;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("修改人")
    private String changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

}
