package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * sku发票信息
 *
 * @author liuqiuyi
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("p_sku_invoice")
public class SkuInvoiceEntity implements Serializable {
    private static final long serialVersionUID = 8053488379674629070L;

    private Long id;

    /**
     * skuId
     */
    private Long skuId;

    /**
     * 发票编码
     */
    private String invoiceCode;

    /**
     * 发票税率：百分数
     */
    private Integer taxRate;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 乐观锁
     */
    private Integer version;
}
