package com.drstrong.health.imapi.domain.dto;

import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * @description: 查询会话列表
 * @author: zzw
 * @date: 2022/9/19
 */
@Accessors(chain = true)
@Data
public class WorkOrderGroupInfoDTO {
    @ApiModelProperty("群聊id")
    private String groupId;

    @ApiModelProperty("患者私聊id")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("医生私聊id")
    private String doctorDaGroupId;

    @ApiModelProperty("私聊类型")
    private Integer groupType;

    @ApiModelProperty("群聊名称")
    private String groupName;

    @ApiModelProperty("群聊最后一条聊天")
    private ChatRecordDTO chatRecordDTO;

    @ApiModelProperty("医生id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("群成员头像")
    private List<String> headerUrlList;

    @ApiModelProperty(value = "医生信息")
    private GroupMemberInfoVO doctorInfo;

    @ApiModelProperty(value = "患者信息")
    private GroupMemberInfoVO patientInfo;

    @ApiModelProperty(value = "销售信息")
    private List<GroupMemberInfoVO> assistantInfos;

    @ApiModelProperty(value = "医助信息")
    private List<GroupMemberInfoVO> doctorAssistantInfos;

    @ApiModelProperty(value = "医生辅助账号信息")
    private List<GroupMemberInfoVO> doctorHelperInfos;
}
