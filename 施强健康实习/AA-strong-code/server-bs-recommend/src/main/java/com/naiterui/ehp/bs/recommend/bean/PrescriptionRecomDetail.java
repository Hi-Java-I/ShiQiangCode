package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 处方推荐明细表
 */
@Data
@Table(name = "prescription_recom_detail")
@Entity
public class PrescriptionRecomDetail implements Serializable {

    private static final long serialVersionUID = -6217658974344153537L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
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
     * 处方推荐ID
     */
    @Column(name = "prescription_recom_id")
    private Long prescriptionRecomId;
    /**
     * 药品Id
     */
    @Column(name = "medicine_id")
    private Long medicineId;
    /**
     * 药品CODE
     */
    @Column(name = "medicine_code")
    private String medicineCode;
    /**
     * 药品名称
     */
    @Column(name = "medicine_name")
    private String medicineName;
    /**
     * 药品数量
     */
    @Column(name = "medicine_num")
    private Integer medicineNum;
    /**
     * 用药周期
     */
    @Column(name = "medicine_cycle")
    private Double medicineCycle;
    /**
     * 用药周期单位
     */
    @Column(name = "medicine_cycle_unit")
    private String medicineCycleUnit;
    /**
     * 药材克数
     */
    @Column(name = "medicine_grams")
    private BigDecimal medicineGrams;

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

    @Column(name = "invalid")
    private Integer invalid;

    @Column(name = "effective")
    private Integer effective;
    @Transient
    @TableField(exist = false)
    private String prescriptionSn;


    @Transient
    public String getPrescriptionSn() {
        return prescriptionSn;
    }

    @Transient
    public void setPrescriptionSn(String prescriptionSn) {
        this.prescriptionSn = prescriptionSn;
    }
}
