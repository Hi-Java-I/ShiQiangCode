package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_medication_recom_detail")
public class MedicationRecomDetail implements java.io.Serializable {

    private Long id;
    private Long recommendId;
    private Long pid;
    private Long skuId;
    private String name;
    private String commonName;
    /**
     * 处方合规化药品名称：通用名+规格
     */
    private String recomName;
    private Integer quantity;

    /**
     * 商品价格 YC-0827版本新增
     */
    private Integer salePrice;
    /**
     * 用法用量
     */
    private String usages;

    /**
     * 备注
     */
    private String bakup;

    /**
     * 用量周期
     */
    private Double dosageCycle;

    /**
     * 用量周期单位
     */
    private String dosageCycleUnit;

    /**
     * 用量次数
     */
    private String dosageCount;

    /**
     * 每次用量
     */
    private String eachDosageCount;

    /**
     * 每次用量单位
     */
    private String eachDoseUnit;

    /**
     * 用药周期
     */
    private Double drugCycle;

    /**
     * 用药周期单位
     */
    private String drugCycleUnit;

    /**
     * 推荐数量单位
     */
    private String quantityUnit;

    /**
     * 服用方法
     */
    private String usageMethod;

    /**
     * 处方类型 0：线上  1：线下
     */
    private Integer prescriptionType;

    /**
     * 服用时间
     */
    private String usageTime;

    private Date createdAt;

    private Date changedAt;

}