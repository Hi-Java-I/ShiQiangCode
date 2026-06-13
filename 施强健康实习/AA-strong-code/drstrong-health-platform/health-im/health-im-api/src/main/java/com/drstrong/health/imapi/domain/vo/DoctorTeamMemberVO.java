package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 医生团队群成员基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class DoctorTeamMemberVO {

    /**
     *  医生信息
     */
    @ApiModelProperty(value = "医生信息",required = true)
    private DoctorTeamMemberInfoVO ownerInfo;

    /**
     *  医生成员信息list
     */
    @ApiModelProperty(value = "患者信息",required = true)
    private List<DoctorTeamMemberInfoVO> memberInfos;

    /**
     * 是否置顶
     */
    @ApiModelProperty(value = "置顶状态 0 未置顶  1 置顶",required = true)
    private Integer top = 0;

    /**
     * 是否免打扰
     */
    @ApiModelProperty(value = "免打扰状态 0非免打扰  1 免打扰",required = true)
    private Integer noDisturbing = 0;

    /**
     * 群组总人数，包括群组
     */
    @ApiModelProperty(value = "群组总人数，不包括群主",required = true)
    private Integer totalNumber;

    /**
     * 团队id
     */
    @ApiModelProperty(value = "团队id",required = true)
    private Long teamId;

    /**
     * 团长id
     */
    @ApiModelProperty(value = "团长id",required = true)
    private Long teamLeaderId;

    /**
     *  医生和患者的群聊id
     */
    @ApiModelProperty(value = "群组id",required = true)
    private String groupId;

    /**
     *  群名称
     */
    @ApiModelProperty(value = "群组名称")
    private String groupName;

    /**
     *  医生和患者的群聊id
     */
    @ApiModelProperty(value = "群组id",required = true)
    private String headImage;
}
