package com.naiterui.ehp.bs.cms.modules.represent.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "员工信息")
public class RepresentInfoDTO {
    @ApiModelProperty(value = "茴茴编号")
    private Long representId;
    @ApiModelProperty(value = "员工姓名")
    private String representName;
    @ApiModelProperty(value = "erp编号")
    private String erpId;
    @ApiModelProperty(value = "职位Id")
    private Long userTitleId;
    @ApiModelProperty(value = "职位名称")
    private String userTitleName;
    @ApiModelProperty(value = " 部门Id")
    private  Integer dptId;
    @ApiModelProperty(value = " 部门名称")
    private  String  dptName;
    @ApiModelProperty(value = " 是否删除")
    private  boolean flag;
    @ApiModelProperty(value = " 入职日期")
    private  String  hireDate;
    @ApiModelProperty(value = " 岗位ID")
    private  Integer jobId;
    @ApiModelProperty(value = " 岗位名称")
    private  String  jobName;
    @ApiModelProperty(value = " 离职日期")
    private  String  leaveDate;
    @ApiModelProperty(value = "用户ID")
    private  Integer userId;
    @ApiModelProperty(value = " 转正日期")
    private  String  regularDate;
    @ApiModelProperty(value = " 员工档案号")
    private  String  staffSn;
    @ApiModelProperty(value = " 员工状态")
    private  Integer stuffState;
    @ApiModelProperty(value = " 员工姓名")
    private  String  trueName;
}