package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;


/**
 * 群聊成员基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class GroupMemberVO {

    /**
     *  医生信息
     */
    @ApiModelProperty(value = "医生信息",required = true)
    private GroupMemberInfoVO ownerInfo;

    /**
     *  患者信息
     */
    @ApiModelProperty(value = "患者信息",required = true)
    private GroupMemberInfoVO patientInfo;

    /**
     *  销售信息
     */
    @ApiModelProperty(value = "销售信息",required = false)
    private GroupMemberInfoVO assistantInfo;

    /**
     *  所有销售信息
     */
    @ApiModelProperty(value = "销售信息", required = false)
    private List<GroupMemberInfoVO> assistantInfos;

    /**
     *  医助信息
     */
    @ApiModelProperty(value = "医助信息",required = true)
    private List<GroupMemberInfoVO> doctorAssistantInfos;

    /**
     *  医生辅助号信息
     */
    @ApiModelProperty(value = "医助信息",required = true)
    private List<GroupMemberInfoVO> doctorHelperInfos;

    /**
     *  问诊消息
     */
    @ApiModelProperty(value = "问诊相关消息",required = true)
    private ConsultInfoVO consultInfo;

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
     *  医生设置的诊费 (接口不返回该参数)
     */
    @ApiModelProperty(value = "诊费",required = false)
    private String charge;
}
