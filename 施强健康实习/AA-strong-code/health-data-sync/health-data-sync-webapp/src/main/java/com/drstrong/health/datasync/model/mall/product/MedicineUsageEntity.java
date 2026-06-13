package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 药品规格用法用量
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Data
@TableName("pms_medicine_usage")
public class MedicineUsageEntity implements Serializable {

    private static final long serialVersionUID = -6225375986337076010L;

    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 关联id
     */
    private Long relationId;

    /**
     * 关联类型 1：西药规格 2：协定方
     */
    private Integer relationType;

    /**
     * 每次几片,几毫克,几粒等等:有适量的情况
     */
    private String eachDosageCount;

    /**
     * 药品单位
     */
    private String eachDoseUnit;

    /**
     * 服用方式
     */
    private String usageMethod;

    /**
     * 服用时间
     */
    private String usageTime;

    private Integer dosageCycle;

    private String dosageCycleUnit;

    private Integer dosageCount;

    private Integer medicationCycle;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
