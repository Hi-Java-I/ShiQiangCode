package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 参与主体归属关系变更日志表
 */
@Data
@TableName("affiliation_change_log")
public class AffiliationChangeLog {

    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("参与主体类型：2-医生，101-医生团队 参考AccountTypeEnum")
    private Integer participantType;

    @ApiModelProperty("参与主体ID")
    private Long participantId;

    @ApiModelProperty("归属对象类型：1-项目，2-医生团队等")
    private Integer affiliationType;

    @ApiModelProperty("归属对象ID")
    private Long affiliationId;

    @ApiModelProperty("行为类型：1-加入，2-退出")
    private Integer actionType;

    @ApiModelProperty("操作时间")
    private Date actionTime;

    @ApiModelProperty("操作原因（如主动加入、管理员移除等）")
    private String reason;

    @ApiModelProperty("操作人ID")
    private Long operatorId;

    @ApiModelProperty("操作人类型：0-系统 AccountType")
    private Integer operatorType;

    @ApiModelProperty("审批记录ID，未走审批则为0")
    private Long approvalId;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("创建人ID")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人ID")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableLogic
    private Integer delFlag;

}
