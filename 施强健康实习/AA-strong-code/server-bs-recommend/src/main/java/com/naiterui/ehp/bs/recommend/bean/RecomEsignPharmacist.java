package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * 药师用户表
 *
 * @author guoyongxiang
 * @date 2019-07-23 16:29
 * @since 1.0.0
 */
@Data
@Table(name = "recom_esign_pharmacist")
@Entity
public class RecomEsignPharmacist {

    /**
     * 用户状态-正常 {@value}
     */
    public static final Integer STATUS_NORMAL = 1;
    /**
     * 用户类型-自动审核用户 {@value}
     */
    public static final Integer TYPE_AUTO_AUDIT_USER = 0;
    /**
     * 用户类型-人工审核用户 {@value}
     */
    public static final Integer TYPE_NORMAL_USER = 1;

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /**
     * 互联网医院Id
     */
    @Column(name = "agency_id")
    private Integer agencyId;
    
    /**
     * 药师ID
     */
    @Column(name = "pharmacist_id")
    private Long pharmacistId;

    /**
     * 用户姓名
     */
    @Column(name = "name")
    private String name;

    /**
     * 手机号
     */
    @Column(name = "phone")
    private String phone;

    /**
     * 身份证号
     */
    @Column(name = "id_card")
    private String idCard;

    /**
     * 用户类型-0:自动审核用户(含普通用户), 1:普通后台用户
     */
    @Column(name = "type")
    private Integer type;

    /**
     * 账户状态-0:停用, 1:正常
     */
    @Column(name = "status")
    private Integer status;
    
    /**
     * 药师类型：1:西医，2:中医
     */
    @Column(name = "pharmacist_type")
    private Integer pharmacistType;

    /**
     * 密码盐
     */
    @Column(name = "salt")
    private String salt;

    /**
     * 加密密码
     */
    @Column(name = "encode_password")
    private String encodePassword;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;

    /**
     * 乐观锁
     */
    @Version
    private Integer version;

    /**
     * 更新标记
     */
    @Column(name = "update_version")
    private Integer updateVersion;
}
