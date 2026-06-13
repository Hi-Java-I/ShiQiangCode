package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class AssistantDrTeamVO {

    /**
     * 团队id
     */
    @ApiModelProperty(value = "团队id")
    private Long teamId;

    /**
     * 团长id
     */
    @ApiModelProperty(value = "团长id")
    private Long teamLeaderId;

    /**
     * 团队头像
     */
    @ApiModelProperty(value = "团队头像")
    private String teamHeadUrl;

    /**
     * 群组id
     */
    @ApiModelProperty(value = "群组id")
    private String groupId;

    /**
     * 团长名称
     */
    @ApiModelProperty(value = "团长名称")
    private String teamLeaderName;

    /**
     * 团队名称
     */
    @ApiModelProperty(value = "团队名称")
    private String teamName;

    /**
     * 入团状态
     */
    @ApiModelProperty(value = "1：已加入 展示'查看' 2： 已申请 展示 '已申请' 3 未申请或已拒绝 展示 '申请入团'")
    private Integer joinStatus;
}
