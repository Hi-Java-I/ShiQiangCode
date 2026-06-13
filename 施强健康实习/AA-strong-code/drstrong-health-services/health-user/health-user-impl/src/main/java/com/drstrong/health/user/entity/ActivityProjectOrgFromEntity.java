package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "activity_project_org_from", autoResultMap = true)
public class ActivityProjectOrgFromEntity implements Serializable {

    private static final long serialVersionUID = 202504081040523523L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 关联活动项目ID
     */
    private Long projectId;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 关联机构ID
     */
    private Long orgId;

    /**
     * 表单状态 (1-启用, 0-禁用)
     */
    private Integer fromStatus;

    /**
     * 表单详情FormFieldDefinitionVO
     */
    private String fromDetail;

    /**
     * 表单背景文案等详情FromBannerDefinitionVO
     */
    private String bannerDetail;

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
