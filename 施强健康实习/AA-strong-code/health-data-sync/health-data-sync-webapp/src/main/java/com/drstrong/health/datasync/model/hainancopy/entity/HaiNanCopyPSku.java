package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.PSku;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 单品表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("p_sku")
@SourceTable(PSku.class)
public class HaiNanCopyPSku extends Model<HaiNanCopyPSku> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * SKU 编码
     */
    private String number;

    /**
     * SKU名称（商品名  通用名  规格）
     */
    private String name;

    /**
     * 包装规格(0.25g*12片*2板/盒)
     */
    private String packingSpec;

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
     * 累计售出
     */
    private Integer totalSale;

    /**
     * 售价(分)
     */
    private Integer salePrice;

    /**
     * 重量(克)
     */
    private Integer weight;

    /**
     * 状态(0:下架,1:正常)
     */
    private Integer status;

    /**
     * 是否默认  0：是  1：否
     */
    private Integer defaultSku;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 商品属性 以数字字典配置为准 
     */
    private Integer commAttribute;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
