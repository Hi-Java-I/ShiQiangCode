package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 医药代表-基础信息
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BsUserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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

    private Long companyId;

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
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 用户中心ID
     */
    private Long ucUserId;

    /**
     * 标记是否注册环信
     */
    private Integer flag;


}
