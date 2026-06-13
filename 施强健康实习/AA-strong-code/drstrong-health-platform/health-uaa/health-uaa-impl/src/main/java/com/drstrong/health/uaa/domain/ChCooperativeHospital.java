package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 合作医院账户信息表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ChCooperativeHospital implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 登陆用户名
     */
    private String username;

    /**
     * 密码
     */
    @EncryptField
    private String pwd;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 账户状态0:禁用，1:正常
     */
    private Integer accountStatus;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
