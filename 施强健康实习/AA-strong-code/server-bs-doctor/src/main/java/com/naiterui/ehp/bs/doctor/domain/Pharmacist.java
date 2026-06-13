package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import lombok.Data;

/**
 * <pre>
 *      药师基本信息
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-29 15:13
 * @since 1.0.0
 */
@Data
@Entity
@Table(name = "pharmacist")
public class Pharmacist {


    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "gender")
    private Integer gender;

    @Column(name = "ethnicity")
    private String ethnicity;

    @Column(name = "phone")
    private String phone;

    @Column(name = "title_id")
    private Integer titleId;

    @Column(name = "card_no")
    private String cardNo;

    @Column(name = "license_no")
    private String licenseNo;

    @Column(name = "license_url")
    private String licenseUrl;

    @Column(name = "skill")
    private String skill;

    @Column(name = "introduction")
    private String introduction;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "changed_at")
    private Date changedAt;

    @Column(name = "changed_by")
    private String changedBy;

    @Version
    private Integer version;

}
