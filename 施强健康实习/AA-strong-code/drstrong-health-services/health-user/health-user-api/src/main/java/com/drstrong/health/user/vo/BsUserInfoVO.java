package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author liping
 * @since 2022/5/24
 */
@Data
@ApiModel
public class BsUserInfoVO {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("ERPId")
    private String erpId;

    @ApiModelProperty("大区id")
    private Long departmentId;

    @ApiModelProperty("公司Id")
    private Long companyId;

    @ApiModelProperty("职位Id")
    private Long titleId;

    @ApiModelProperty("销售部门名称")
    private String deptName;

    @ApiModelProperty("账户状态0:正常，1:离职")
    private Integer accountStatus;

    @ApiModelProperty("离职时间")
    private LocalDateTime resignationTime;

    @ApiModelProperty("注册时间")
    private Date createdAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("修改人")
    private String changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("用户中心的userId")
    private Long ucUserId;

    @ApiModelProperty("标记是否注册环信")
    private Boolean flag;

    @ApiModelProperty("用户中心医生Id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

}
