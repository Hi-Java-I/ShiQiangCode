package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@TableName("work_order_excellent_case")
public class WorkOrderExcellentCase {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "优秀案例的用户ID")
    private Long excellentUserId;

    @ApiModelProperty(value = "优秀案例的用户角色类型")
    private Integer excellentUserRoleType;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "工单业务类型：com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum")
    private Integer workOrderType;

    @ApiModelProperty(value = "审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核时间")
    private Date auditTime;

    @ApiModelProperty(value = "审核备注")
    private String auditRemarks;

    @ApiModelProperty(value = "案例背景")
    private String caseBackground;

    @ApiModelProperty(value = "案例内容")
    private String caseContent;

    @ApiModelProperty(value = "案例结果")
    private String caseResult;

    @ApiModelProperty(value = "案例价值")
    private String caseValue;

    @ApiModelProperty(value = "上传人部门ID")
    private Long deptId;

    @ApiModelProperty(value = "上传人部门IDS")
    private String departmentIds;

    @ApiModelProperty(value = "json类型：BD的基本信息和组织架构信息，包括erpId、宣广处、分公司、大区")
    private String bdInfo;

    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date changedAt;

    @ApiModelProperty(value = "修改人")
    private Long changedBy;

    @ApiModelProperty(value = "删除标识：0-未删除  1-删除")
    @TableLogic
    private Boolean delFlag;
}