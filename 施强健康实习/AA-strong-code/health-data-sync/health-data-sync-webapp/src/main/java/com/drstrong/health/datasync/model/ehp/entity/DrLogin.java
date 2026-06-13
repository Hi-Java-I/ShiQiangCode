package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;

import com.drstrong.health.datasync.annotation.EhpJoin;
import com.drstrong.health.datasync.annotation.EhpJoins;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrLogin;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_login")
public class DrLogin extends Model<DrLogin> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @EhpJoins({
            @EhpJoin(value = "id",clazz = HaiNanDrLogin.class),
            @EhpJoin(value = "user_id" ,clazz = HaiNanDoctor.class)
    })
    private Long id;

    /**
     * 电话
     */
    private String phoneNum;

    /**
     * 密码
     */
    private String password;

    /**
     * 推荐人的推荐码(上级)
     */
    private String inviterCode;

    /**
     * 推广类型0:商务代表，1:医生,2:其他(主动注册)
     */
    private Integer type;

    /**
     * 关联Id(上级)，即邀请码对应的商务代表或者医生的id
     */
    private Long relationId;

    /**
     * 密码盐
     */
    private String salt;

    /**
     * 推荐码（本人）
     */
    private String recommCode;

    /**
     * 最后一次登陆时间
     */
    private Date lastLoginTime;

    /**
     * 医生已登陆token
     */
    private String token;

    /**
     * 设备编号
     */
    private String deviceSn;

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
     * 最近改密时间
     */
    private Date lastPwdModify;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 页面注册类型(推广),0:app，1:微信，2:dayone小程序,3:H5注册页
     */
    private Integer regType;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 手机密文
     */
    private String encryptMobile;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
