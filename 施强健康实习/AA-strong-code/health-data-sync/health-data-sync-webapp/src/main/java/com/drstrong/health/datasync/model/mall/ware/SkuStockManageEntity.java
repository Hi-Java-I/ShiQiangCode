package com.drstrong.health.datasync.model.mall.ware;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lsx
 * @projectName health-mall-ware
 * @desc 库存管理
 * @createTime 2021/12/13 10:37
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("wms_sku_stock")
public class SkuStockManageEntity implements Serializable {
    private static final long serialVersionUID = 8498028506851891110L;

    /**
     * 自增主键
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 店铺ID
     */
    private Long storeId;

    /**
     * 中药管理编码
     */
    private String skuCode;

    /**
     * 商品字典表编码
     */
    private String productDicCode;

    /**
     * 预占库存数量（毫克）
     */
    private Long willQuantity;

    /**
     * 占用库存 （毫克）
     */
    private Long takeUpQuantity;

    /**
     * 可销虚拟库存（毫克）,null代表无限库存或--
     */
    private Long virtualQuantity;

    /**
     * 库存类型:0:实物 1:无限 2：虚拟
     */
    private Integer stockType;

    /**
     * 成本价
     */
    private Long costPrice;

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
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 乐观锁字段
     */
    private Integer version;
}
