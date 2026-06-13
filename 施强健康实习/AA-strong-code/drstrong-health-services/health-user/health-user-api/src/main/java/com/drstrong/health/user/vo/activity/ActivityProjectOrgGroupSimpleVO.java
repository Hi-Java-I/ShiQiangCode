package com.drstrong.health.user.vo.activity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName ActivityProjectOrgGroupSimpleVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:31
 */
@Data
public class ActivityProjectOrgGroupSimpleVO implements Serializable {
    private static final long serialVersionUID = 202503141832523523L;

    /**
     * 主键
     */
    private Long id;
    /**
     * 关联活动项目ID
     */
    private Long projectId;
    /**
     * 关联活动项目Code
     */
    private String projectCode;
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
     * 入组分类编码(唯一)
     */
    private String groupCategoryCode;
    /**
     * 随访分类编码(唯一)
     */
    private String followCategoryCode;
    /**
     * 入组条件数据
     */
    private String groupDetail;
    /**
     * 随访条件数据
     */
    private String followDetail;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改人
     */
    private Long changedBy;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 备注
     */
    private String remarks;
    /**
     * 是否删除（0：未删除，1：删除）
     */
    private Integer delFlag;
}
