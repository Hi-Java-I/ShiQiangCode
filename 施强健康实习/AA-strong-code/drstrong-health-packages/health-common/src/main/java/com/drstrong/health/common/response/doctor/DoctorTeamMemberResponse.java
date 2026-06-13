package com.drstrong.health.common.response.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2025/5/13 20:33
 */
@Data
public class DoctorTeamMemberResponse implements Serializable {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "团队ID")
    private Long teamId;

    @ApiModelProperty(value = "成员类型：1医生，6医助")
    private Integer memberType;

    @ApiModelProperty(value = "成员ID")
    private Long memberId;

    @ApiModelProperty(value = "成员用户中心ID")
    private Long ucMemberId;

    @ApiModelProperty(value = "成员姓名")
    private String memberName;

    @ApiModelProperty(value = "成员头像")
    private String memberHeadUrl;

    @ApiModelProperty(value = "群角色：1成员，2管理员 3 上级专家")
    private Integer groupRole;

    @ApiModelProperty(value = "入群时间")
    private LocalDateTime joinTime;

    @ApiModelProperty(value = "退群时间，包括主动退群和被动移除")
    private LocalDateTime exitTime;

    @ApiModelProperty(value = "是否已退出群聊：0未退群，1已退群")
    private Integer exitFlag;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImg;

    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "科室id")
    private Integer departmentId;

    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String titleId;

}