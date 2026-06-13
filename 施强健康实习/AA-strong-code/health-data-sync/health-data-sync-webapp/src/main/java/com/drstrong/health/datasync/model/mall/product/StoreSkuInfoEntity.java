package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.product.handler.mybatis.LongListTypeHandler;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/6/8 14:34
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "pms_store_sku_info", autoResultMap = true)
public class StoreSkuInfoEntity implements Serializable {
    private static final long serialVersionUID = -5946977622740078345L;

    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * sku类型 0-商品，1-药品，2-中药，3-协定方
     */
    private int skuType;

    /**
     * sku编码 商品-p开头，药品-m开头，中药-z开头，协定方-x开头
     */
    private String skuCode;

    /**
     * sku名称
     */
    private String skuName;

    /**
     * 安全用药库的 code
     */
    private String medicineCode;

    /**
     * 店铺id
     */
    private Long storeId;

    /**
     * 价格，单位：分
     */
    private Long price;

    /**
     * sku上下架状态；0-未上架，1-已上架
     */
    private int skuStatus;

    /**
     * 排序展示，默认为1
     */
    private int sort;

    /**
     * sku关联的供应商信息，json存储
     */
    @TableField(value = "supplier_info", typeHandler = LongListTypeHandler.class)
    private List<Long> supplierInfo;

    /**
     * 前台分类信息
     */
    @TableField(value = "front_category_info", typeHandler = LongListTypeHandler.class)
    private List<Long> frontCategoryInfo;

    /**
     * 后台分类信息
     */
    private Long backCategoryInfo;

    /**
     * sku标签信息，json存储
     */
    @TableField(value = "label_info", typeHandler = LongListTypeHandler.class)
    private List<Long> labelInfo;

    /**
     * sku上架时间
     */
    private LocalDateTime upTime;

    /**
     * sku下架时间
     */
    private LocalDateTime downTime;

    /**
     * 老架构中的skuId，对应ehp库中的p_sku表主键，兼容老数据需要
     */
    private Long oldSkuId;

    /**
     * 老架构中的skuCode，对应ehp库中的p_sku表number，兼容老数据需要
     */
    private String oldSkuCode;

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

    public static StoreSkuInfoEntity buildDefault(Long operatorId) {
        StoreSkuInfoEntity storeSkuInfoEntity = new StoreSkuInfoEntity();
        storeSkuInfoEntity.setFrontCategoryInfo(Lists.newArrayList());
        storeSkuInfoEntity.setBackCategoryInfo(0L);
        storeSkuInfoEntity.setSupplierInfo(Lists.newArrayList());
        storeSkuInfoEntity.setLabelInfo(Lists.newArrayList());
        storeSkuInfoEntity.setVersion(1);
        storeSkuInfoEntity.setDelFlag(DelFlagEnum.UN_DELETED.getCode());
        storeSkuInfoEntity.setCreatedBy(operatorId);
        storeSkuInfoEntity.setChangedAt(LocalDateTime.now());
        storeSkuInfoEntity.setChangedAt(LocalDateTime.now());
        storeSkuInfoEntity.setChangedBy(operatorId);
        storeSkuInfoEntity.setSort(1);
        storeSkuInfoEntity.setOldSkuId(0L);
        storeSkuInfoEntity.setOldSkuCode("");
        return storeSkuInfoEntity;
    }
}
