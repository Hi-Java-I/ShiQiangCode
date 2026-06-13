package com.drstrong.health.im.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 医药代表-基础信息
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BsUserInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 联系电话
     */
    private String phone;

    private String erpId;

    /**
     * 大区id
     */
    private Long departmentId;

    /**
     * 职位Id
     */
    private Long titleId;

    /**
     * 账户状态0:正常，1:离职
     */
    private Integer accountStatus;

    /**
     * 离职时间
     */
    private LocalDateTime resignationTime;

    /**
     * 用户中心ID
     */
    private Long ucUserId;

    /**
     * 标识是否注册环信 默认0为未注册， 1为已注册
     */
    private Integer flag;
}
