package com.naiterui.ehp.bs.doctor.vo.team;

import lombok.Data;

/**
 * @author lx
 * @date 2023/3/20 10:38
 */
@Data
public class MyRelatedTeamVO {
    public static final Integer TYPE_OF_CREATED = 1;
    public static final Integer TYPE_OF_JOINED = 2;
    /**
     * 群id
     */
    private String groupId;
    /**
     * 团队id
     */
    private long teamId;
    /**
     * 团队名字
     */
    private String teamName;
    /**
     * 团队类型
     */
    private long teamType;
    /**
     * 团长名字
     */
    private String teamLeaderName;
    /**
     * 团长用户id
     */
    private Long teamLeaderUcId;

    private Long teamLeaderId;

    private Integer teamRole;
}
