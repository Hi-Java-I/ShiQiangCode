package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2021/11/2 11:15
 */
@Data
@Accessors(chain = true)
@ApiModel
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupOperateRecordDTO {

    @ApiModelProperty("医生团队ID")
    private Long teamId;

    @ApiModelProperty("环信群组id")
    @NotNull(message = "环信群组id不能为空")
    private String groupId;


    @ApiModelProperty("发起人类型：0患者，1医生，6医助")
    @NotNull(message = "发起人类型不能为空")
    private Integer createdUserType;

    @ApiModelProperty("发起人角色 0-团长 1-成员 2-管理员 ")
    private Integer createdUserRole;

    @ApiModelProperty("发起人ID")
    @NotNull(message = "发起人ID不能为空")
    private Long createdUserId;

    @ApiModelProperty("发起人用户中心ID")
    @NotNull(message = "发起人用户中心ID不能为空")
    private Long createdBy;

    @ApiModelProperty("发起人姓名")
    @NotNull(message = "发起人姓名不能为空")
    private String createdUsername;

    @ApiModelProperty("团长姓名")
    private String leaderName;

    @ApiModelProperty("通知头像url")
    private String noticeHeadUrl;

    @ApiModelProperty("被操作人头像url")
    private String memberHeadUrl;



    @ApiModelProperty("被处理人类型：0患者，1医生，6医助")
    private Integer targetUserType;

    @ApiModelProperty("被处理人ID")
    private Long targetUserId;

    @ApiModelProperty("被处理人用户中心ID")
    private Long targetUcUserId;

    @ApiModelProperty("被处理人姓名")
    private String targetUsername;


    @ApiModelProperty("操作记录id")
    private Long operateRecordId;

    @ApiModelProperty("事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群")
    private Integer eventType;

}
