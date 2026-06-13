package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@ApiModel("团队成员快照数据")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamSnapshotInfoResponse {

    @ApiModelProperty(value = "团队ID")
    private Long teamId;

    @ApiModelProperty(value = "团队ID")
    private Long memberId;

    @ApiModelProperty(value = "团队名称")
    private Long ucMemberId;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-新医生团队")
    private String memberName;

    @ApiModelProperty(value = "群角色：0团长 1成员 2管理员 3上级专家")
    private Integer groupRole;

    @ApiModelProperty(value = "入群时间")
    private Date joinTime;

    @ApiModelProperty(value = "退群时间，包括主动退群和被动移除")
    private Date exitTime;

    @ApiModelProperty(value = "是否已退出群聊：0未退群，1已退群")
    private Integer exitFlag;

    @ApiModelProperty(value = "成员类型：1医生，6医助")
    private Integer memberType;

    @ApiModelProperty(value = "医院ID")
    private Long hospitalId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "科室id")
    private Long departmentId;

    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private Integer titleId;

    @ApiModelProperty(value = "数据写入时间")
    private Date writeTime;

    @ApiModelProperty(value = "删除标记：0-未删除，1-已删除")
    private Integer deleteFlag;

}
