package com.drstrong.health.im.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 用户信息表
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UcUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 性别 0：未知 1：男性 2：女性
     */
    private Boolean gender;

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
    private Boolean accountStatus;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Boolean delFlag;

    /**
     * erp_id
     */
    private String erpId;

    /**
     * 标记是否注册环信
     */
    private Boolean flag;

}
