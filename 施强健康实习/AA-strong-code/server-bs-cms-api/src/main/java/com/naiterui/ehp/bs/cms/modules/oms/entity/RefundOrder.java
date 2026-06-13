package com.naiterui.ehp.bs.cms.modules.oms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      订单退款表
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-02-19 10:27
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("e_refund_order")
public class RefundOrder extends BaseEntity implements java.io.Serializable {
    private static final long serialVersionUID = -7005881775487424507L;

    /**
     * 退货订单表ID
     */
    private Long returnGoodsOrderId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    private String orderSn;

    /**
     * 退款金额
     */
    @Fen2Yuan
    private Integer refundAmount;

    /**
     * 0:待审核 1:审核不通过 2:审核通过 3：已退款
     */
    @Dict(type = "refund_order_status")
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}
