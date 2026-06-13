package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("activity_project_patient")
@Accessors(chain = true)
public class ActivityProjectPatientEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("用户类型:AccountTypeEnum")
    private Integer userType;

    @ApiModelProperty("用户ucId")
    private Long ucUserId;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("用户状态：1-已失效 0-未失效")
    private Integer userStatus;

    @ApiModelProperty("微信应用用户唯一标识")
    private String unionId;

    @ApiModelProperty("绑定来源 ActivityUserBindSourceEnum")
    private Integer bindSource;

    @ApiModelProperty("数字营销医生单人开关 0关闭 1开启")
    private Integer backlogFlag;

    @ApiModelProperty("版本号")
    @Version
    private Integer version;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableLogic
    private Integer delFlag;

}
