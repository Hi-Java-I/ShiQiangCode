package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 用户信息表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class UcUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 用户名
     */
    private String nickname;

    /**
     * 用户真实姓名
     */
    private String realName;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 身份证
     */
    private String idCard;

    /**
     * 性别 0：男性 1：女性 2：未知
     */
    private Integer gender;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 微信唯一标识
     */
    private String unionId;

    /**
     * 苹果唯一标识
     */
    private String appleId;

    /**
     * 密码
     */
    private String pwd;

    /**
     * 盐
     */
    private String salt;

    /**
     * 头像地址
     */
    private String headUrl;

    /**
     * 状态  0：禁用   1：正常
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

    @TableField(exist = false)
    private List<UcRole> ucRoleList;

    @TableField(exist = false)
    private boolean isNewRoleUser;

    /**
     * 手机密文
     */
    @EncryptField(coveredBy = "mobile")
    private String encryptMobile;
    /**
     * 身份证密文
     */
    @EncryptField(coveredBy = "idCard")
    private String encryptIdCard;
}
