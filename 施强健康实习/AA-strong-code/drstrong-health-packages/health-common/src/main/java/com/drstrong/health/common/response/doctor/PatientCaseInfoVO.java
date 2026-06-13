package com.drstrong.health.common.response.doctor;

import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:58
 */
@Data
public class PatientCaseInfoVO implements Serializable {

    @ApiModelProperty("id")
    private Long id;

    /**
     *  医生ID
     */
    @ApiModelProperty("医生ID")
    private Long doctorId;

    /**
     *  医生用户ID
     */
    @ApiModelProperty("医生用户ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医院名称" )
    private String hospitalName;

    @ApiModelProperty(value = "医生姓名" )
    private String doctorName;

    @ApiModelProperty(value = "医生头像头像" )
    private String doctorHeadUrl;

    @ApiModelProperty(value = "成员姓名" )
    private String teamMemberName;

    @ApiModelProperty(value = "成员角色" )
    private Integer teamMemberRole;

    @ApiModelProperty(value = "团长头像" )
    private String teamMemberHeadUrl;

    /**
     *  病例已读状态 0-未读 1-已读
     */
    @ApiModelProperty("病例已读状态 0-未读 1-已读")
    private Integer readStatus;

    /**
     *  医生团队ID
     */
    @ApiModelProperty("医生团队ID")
    private Long doctorTeamId;

    /**
     *  患者头像
     */
    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    /**
     * 分享病例消息卡片消息id
     */
    @ApiModelProperty("分享病例消息卡片消息id")
    private Long shareCaseMessageId;

    /**
     * 被分享的群聊id
     */
    @ApiModelProperty("被分享的群聊id")
    private String groupId;

    /**
     *  患者ID
     */
    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    /**
     *  患者姓名
     */
    @ApiModelProperty("患者姓名")
    private String patientName;

    /**
     *  性别（0:女，1:男，2:未知）
     */
    @ApiModelProperty("性别（0:女，1:男，2:未知）")
    private Integer patientGender;

    /**
     *  年龄
     */
    @ApiModelProperty("年龄")
    private Integer patientAge;

    /**
     *  小结内容
     */
    @ApiModelProperty("小结内容")
    private String summary;

    /**
     *  聊天记录ids
     */
    @ApiModelProperty("聊天记录ids")
    private List<ImMsgRecordVO> imMsgId;

    /**
     *  指导意见
     */
    @ApiModelProperty("指导意见")
    private String guidanceAdvice;

    /**
     *  治疗方案ids
     */
    @ApiModelProperty("治疗方案ids")
    private List<String> recomIds;

    /**
     *  备注
     */
    @ApiModelProperty("备注")
    private String remarks;

}