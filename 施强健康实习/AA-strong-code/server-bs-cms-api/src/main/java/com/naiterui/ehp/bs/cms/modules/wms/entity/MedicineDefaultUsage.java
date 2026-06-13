package com.naiterui.ehp.bs.cms.modules.wms.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      药品默认用法用量
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-21 10:57
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_medicine_default_usage")
public class MedicineDefaultUsage extends BaseEntity implements Serializable {


    private static final long serialVersionUID = -3996205116573455692L;

    /**
     * 药品skuId
     */
    private Long skuId;

    /**
     * 几月、几日 、几小时:有0.5的情况
     */
    private Double dosageCycle;

    /**
     * 单位：日、隔日、小时、周、月等
     */
    private String dosageCycleUnit;

    /**
     * 次数:有若干次的情况
     */
    private Integer dosageCount;

    /**
     * 每次几片,几毫克,几粒等等:有适量的情况
     */
    private String eachDosageCount;

    /**
     * 药品单位
     */
    private String eachDoseUnit;

    /**
     * 服用时间
     */
    private String usageTime;

    /**
     * 服用方式
     */
    private String usageMethod;

    /**
     * 最小规格包装数（如：一盒有多少片 ）
     */
    private Double packagSpec;

    /**
     * 药品单位:盒、瓶
     */
    private String quantityUnit;

}
