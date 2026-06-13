package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDetail;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用药推荐详情
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_medication_recom_detail")
@SourceTable(DrMedicationRecomDetail.class)
public class HaiNanCopyDrMedicationRecomDetail extends Model<HaiNanCopyDrMedicationRecomDetail> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 推荐ID
     */
    private Long recommendId;

    /**
     * 商品ID
     */
    private Long pid;

    /**
     * skuId
     */
    private Long skuId;

    /**
     * 商品名
     */
    private String name;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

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
     * 用法
     */
    private String usageMethod;

    /**
     * 使用时间
     */
    private String usageTime;

    /**
     * 用药周期
     */
    private Double drugCycle;

    /**
     * 用药周期单位
     */
    private String drugCycleUnit;

    /**
     * 推荐购买数量单位
     */
    private String quantityUnit;

    /**
     * 药品销售价格(单位：分)
     */
    private Integer salePrice;

    /**
     * 处方合规化药品名称：通用名+规格
     */
    private String recomName;

    /**
     * 处方类型 0：线上  1：线下
     */
    private Integer prescriptionType;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
