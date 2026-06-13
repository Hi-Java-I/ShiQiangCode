package com.naiterui.ehp.bs.recommend.bean;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

/**
 * 电子签名用户-医生用户
 *
 * @author guoyongxiang
 * @date 2019-07-31 10:51
 * @since 1.0.0
 */
@Data
@Table(name = "recom_esign_doctor")
@Entity
public class RecomEsignDoctor {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /**
     * CMS中的用户名
     */
    @Column(name = "doctor_id")
    private Long doctorId;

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
     * 签章图片地址
     */
    @Column(name = "seal_image")
    private String sealImage;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    /**
     * 修改标识符
     */
    @Column(name = "update_version")
    private Integer updateVersion;
}
