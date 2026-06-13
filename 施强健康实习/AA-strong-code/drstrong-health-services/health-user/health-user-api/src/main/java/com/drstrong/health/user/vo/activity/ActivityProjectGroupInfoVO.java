package com.drstrong.health.user.vo.activity;

import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectGroupInfoVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 17:44
 */
@Data
public class ActivityProjectGroupInfoVO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 关联活动项目ID
     */
    private Long projectId;
    /**
     * 关联机构ID
     */
    private Long orgId;
    /**
     * 临观组名称
     */
    private String groupName;
    /**
     * 临观组简介
     */
    private String groupDescription;
    /**
     * 临观组状态 (1-启用, 0-禁用)
     */
    private Integer groupStatus;
    /**
     * 组内患者总数
     */
    private Integer patientCount;
}
