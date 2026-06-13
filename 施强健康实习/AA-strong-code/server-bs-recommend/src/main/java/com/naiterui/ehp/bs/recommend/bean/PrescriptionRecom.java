package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 处方推荐表
 */
@Data
@Table(name = "prescription_recom")
@Entity
public class PrescriptionRecom implements Serializable {

    private static final long serialVersionUID = 8479959735054712777L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * 推荐处方名称
     */
    @Column(name = "name")
    private String name;

    /**
     * 处方编号
     */
    @Column(name = "prescription_sn")
    private String prescriptionSn;

    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    @Column(name = "recom_type")
    private Integer recomType;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    @Column(name = "agency_id")
    private Integer agencyId;

    /**
     * 用法用量
     */
    @Column(name = "usage_dosage", columnDefinition = "mediumtext")
    private String usageDosage;

    /**
     * 处方禁忌
     */
    @Column(name = "prescription_taboo", columnDefinition = "mediumtext")
    private String prescriptionTaboo;

    /**
     * 推荐理由
     */
    @Column(name = "recom_reason", columnDefinition = "mediumtext")
    private String recomReason;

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

    @Version
    private Integer version;

    /**
     * 作废状态：0 正常 1 作废
     */
    @Column(name = "invalid")
    private Integer invalid;

    /**
     * 有效状态：0 无效 1 有效
     */
    @Column(name = "effective")
    private Integer effective;

    /**
     * 来源 1：平台 ， 2：医生
     */
    @Column(name = "prescription_source")
    private Integer prescription_source;

    /**
     * 医生ID
     */
    @Column(name = "doctor_id")
    private Long doctorId;

    /**
     * 来源备注
     */
    @Column(name = "source_remark", columnDefinition = "text")
    private String sourceRemark;

    /**
     * 使用次数
     */
    @Column(name = "frequency")
    private Integer frequency;

    /**
     * 使用次数
     */
    @Column(name = "base_frequency_num")
    private Integer baseFrequencyNum;

    /**
     * 推荐处方图片
     */
    @TableField(value = "imageUrl")
    @Column(name = "imageUrl")
    private String imageUrl;

    /**
     * 关联业务ID
     */
    @Column(name = "associated_business_id")
    private String associatedBusinessId;


    /**
     * 首次使用上架时间
     */
    @Column(name = "first_use_time")
    private Date firstUseTime;

    /**
     * 审核状态
     */
    @Column(name = "audit_status")
    private Integer auditStatus;

    /**
     * 分类信息
     */
    @Column(name = "front_category_info",columnDefinition = "json")
    private String frontCategoryInfo;

}
