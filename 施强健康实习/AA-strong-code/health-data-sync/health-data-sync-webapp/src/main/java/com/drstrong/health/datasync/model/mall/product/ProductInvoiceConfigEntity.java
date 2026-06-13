package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description 商品发票的税收编码&税率配置表
 * @since 2023/11/29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("pms_product_invoice_config")
public class ProductInvoiceConfigEntity implements Serializable {

    private static final long serialVersionUID = 5900562891835996150L;

    public static final Integer INVOICE_TYPE_DEFAULT = 0;

    public static final Integer INVOICE_TYPE_CUSTOM = 1;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 后台分类id（一级）
     */
    private Long backCategoryId;

    /**
     * 发票税率类型 0-默认值，1-自定义
     */
    private Integer invoiceType;

    /**
     * 商品库规格编码
     */
    private String specCode;

    /**
     * 发票编码
     */
    private String invoiceCode;

    /**
     * 发票税率百分数：0-100
     */
    private Integer taxRate;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
