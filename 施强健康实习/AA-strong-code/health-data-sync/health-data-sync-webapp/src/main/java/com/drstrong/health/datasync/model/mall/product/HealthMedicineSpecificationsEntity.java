package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description HealthMedicineSpecificationsEntity
 * @since 2023/10/9
 */
@Data
@TableName("pms_health_medicine_specifications")
public class HealthMedicineSpecificationsEntity implements Serializable {

    private static final long serialVersionUID = 2704879186262676613L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 药品ID
     */
    private Long medicineId;

    /**
     * 规格 编码
     */
    private String specCode;

    /**
     * 包装规格(0.25g*12片*2板/盒)
     */
    private String packingSpec;

    /**
     * 零售建议价格 单位：分
     */
    private Long suggestedRetailPrice;

    /**
     * 图片json
     */
    private String specImageInfo;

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
