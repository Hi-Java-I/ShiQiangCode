package com.drstrong.health.user.dto.request;

import lombok.Data;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/10/21 19:25
 */
@Data
public class UcUserSignInfoRequest {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long ucUserId;

    /**
     * 账户类型
     */
    private Integer ucRoleType;

    /**
     * 工作地点
     */
    private String workplace;

    /**
     * 签到手机
     */
    private String signPhone;

    /**
     * 签到时间
     */
    private Date signTime;

    /**
     * 用户来源
     */
    private String userSource;

    /**
     * 用户职业
     */
    private String userOccupation;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
