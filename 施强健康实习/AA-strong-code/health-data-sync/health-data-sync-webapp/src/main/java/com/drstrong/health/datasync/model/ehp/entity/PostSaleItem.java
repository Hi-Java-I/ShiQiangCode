package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("e_postsale_order_item")
public class PostSaleItem extends Model<PostSaleItem> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 订单ID
     */
    private Long salesId;
    /**
     * 处方ID
     */
    private Long recomId;
    /**
     * sku id
     */
    private Long skuId;
    /**
     * sku 名称
     */
    private String skuName;
    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 中宝反馈总数量
     */
    private BigDecimal erpcount = BigDecimal.ZERO;
    /**
     * 中宝反馈合格数量
     */
    private BigDecimal countOk = BigDecimal.ZERO;
    /**
     * 中宝反馈不合格数量
     */
    private BigDecimal countFail = BigDecimal.ZERO;
    /**
     * 售价
     */
    private Integer salePrice;
    /**
     * 退货数量
     */
    private BigDecimal returnQuantity;
    /**
     * 退款金额
     */
    private Integer returnPrice;
    /**
     * 实退金额（退款金额）(分)
     */
    private Integer shouldRefund;
    /**
     * 规格
     */
    private String specification;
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
}
