package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.product.model.entity.category.BaseStandardEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 西药药品规格
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Data
@TableName("pms_western_medicine_specifications")
public class WesternMedicineSpecificationsEntity implements Serializable {


    private static final long serialVersionUID = -5684299008575008500L;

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
     * 规格名称（商品名  通用名  规格）
     */
    private String specName;

    /**
     * 国家统一药品编码
     */
    private String standardSpecCode;

    /**
     * 包装规格(0.25g*12片*2板/盒)
     */
    private String packingSpec;

    /**
     * 零售建议价格 单位：分
     */
    private Long suggestedRetailPrice;

    /**
     * 外包装单位（盒,瓶...)
     */
    private String packingUnit;

    /**
     * 最小包装单位（片,粒...）
     */
    private String packingUnitLimit;

    /**
     * 单位包装规格数量（24）
     */
    private Integer packingUnitNumber;

    /**
     * 规格单位（板）
     */
    private String specUnit;

    /**
     * 规格值
     */
    private Integer specValue;

    /**
     * 规格
     */
    private String specification;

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
