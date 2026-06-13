package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MeetingInvitationMessage implements ImMessage {

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "邀请人账号")
    private String inviterAccount;

    @ApiModelProperty(value = "邀请人姓名")
    private String inviterName;

    @ApiModelProperty(value = "邀请人头像")
    private String inviterImg;

    @ApiModelProperty(value = "被邀请人账号")
    private String inviteeAccount;

    @ApiModelProperty(value = "被邀请人姓名")
    private String inviteeName;

    @ApiModelProperty(value = "被邀请人头像")
    private String inviteeImg;

    @ApiModelProperty(value = "邀请文案")
    private String invitationText;

    @ApiModelProperty(value = "roomId")
    private String roomId;

    @ApiModelProperty(value = "问诊id")
    private String consultId;

    @ApiModelProperty(value = "确认时间")
    private String confirmTime;

}
