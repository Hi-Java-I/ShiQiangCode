package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 重复开票关联表
 * @createTime 2023/01/04 20:44
 * @since
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_invoice_relation")
public class OrderInvoiceRelationDO implements Serializable {


    private static final long serialVersionUID = -7879137280704133580L;
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 调用诺诺的订单号
     */
    private String invoiceOrderSn;

    /**
     * 开票时间
     */
    private Date issueTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;
}
