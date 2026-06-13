package com.naiterui.ehp.bs.doctor.vo.team;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 我加入的团队VO
 */
@Data
public class MyJoinedTeamVO {
    /**
     * 团队id
     */
    private long teamId;

    /**
     * 团队名称
     */
    private String teamName;

    /**
     * 团队头像URL
     */
    private String headImage;

    /**
     * 团队成员数
     */
    private Integer memberCount;

    /**
     * 群id
     */
    private String groupId;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-项目医生团队")
    private Integer teamType;
}