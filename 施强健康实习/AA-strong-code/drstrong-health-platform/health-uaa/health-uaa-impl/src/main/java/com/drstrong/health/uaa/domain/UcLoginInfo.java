package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.drstrong.health.uaa.domain.login.Login;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 系统访问记录
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class UcLoginInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 设备编号
     */
    private String deviceSn;

    /**
     * 登录平台类型 1 患者 2 医生
     */
    private Integer accountType;

    /**
     * 登录平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝
     */
    private Integer platformType;


    /**
     * 登录方式 ：1 手机登录 2 微信登录 3 密码登录
     */
    private Integer loginType;

    /**
     * 机型
     */
    private String model;

    /**
     * 登录IP
     */
    private String ip;

    /**
     * 登录地
     */
    private String loginAddr;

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

    public static UcLoginInfo initByLoginAndUserId(Login login, Long userId) {
        UcLoginInfo ucLoginInfo = new UcLoginInfo();
        ucLoginInfo.setUserId(userId);
        ucLoginInfo.setDeviceSn(login.getDeviceSN());
        ucLoginInfo.setAccountType(login.getAccountType());
        ucLoginInfo.setPlatformType(login.getPlatformType());
        ucLoginInfo.setLoginType(login.getLoginType());
        ucLoginInfo.setModel(login.getModel());
        ucLoginInfo.setIp(login.getIp());
        return ucLoginInfo;
    }

    public void init() {
        this.createdBy = 0L;
    }
}
