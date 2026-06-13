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
 * @author zkp
 * @date 2023/03/17 11:15
 */
@Data
@Accessors(chain = true)
@ApiModel
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupAdminSetDTO {

    @ApiModelProperty("环信群组id")
    @NotNull(message = "环信群组id不能为空")
    private String groupId;


    @ApiModelProperty("事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群, 8设置管理员 9取消管理员")
    @NotNull(message = "事件类型不能为空")
    private Integer eventType;


    @ApiModelProperty("群主ucId")
    @NotNull(message = "群主ucId不能为空")
    private Long leaderUcId;

    @ApiModelProperty("群主id")
    @NotNull(message = "群主id不能为空")
    private Long leaderId;

    @ApiModelProperty("群主名称")
    @NotNull(message = "群主名称不能为空")
    private String leaderName;


    @ApiModelProperty("通知头像url")
    private String noticeHeadUrl;


    @ApiModelProperty("管理员类型：0患者，1医生，6医助")
    @NotNull(message = "管理员类型不能为空")
    private Integer adminUserType;


    @ApiModelProperty("管理员ID")
    @NotNull(message = "管理员ID不能为空")
    private Long adminUserId;

    @ApiModelProperty("管理员用户中心ID")
    @NotNull(message = "管理员用户中心ID不能为空")
    private Long adminUcUserId;

    @ApiModelProperty("管理员姓名")
    @NotNull(message = "管理员姓名不能为空")
    private String adminName;

}
