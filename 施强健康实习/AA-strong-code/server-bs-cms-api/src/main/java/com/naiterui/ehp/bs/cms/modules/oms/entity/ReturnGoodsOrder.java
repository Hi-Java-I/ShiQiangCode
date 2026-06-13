package com.naiterui.ehp.bs.cms.modules.oms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      退货订单主表
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-02-19 10:27
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("e_return_goods_order")
public class ReturnGoodsOrder extends BaseEntity implements java.io.Serializable {
    /**
     * 退货来源 主动退货
     */
    public static final int ORDER_SOURCE_TAKE_INITIATIVE_TO = 0;
    /**
     * 退货来源 用户拒收
     */
    public static final int ORDER_SOURCE_REFUSE_TO_ACCEPT = 1;
    /**
     * 订单状态 待审核
     */
    public static final int STATUS_TO_AUDIT = 0;
    /**
     * 订单状态 客服审核不通过
     */
    public static final int STATUS_AUDIT_NOT_THROUGH = 1;
    /**
     * 订单状态 客服审核通过
     */
    public static final int STATUS_AUDIT_THROUGH = 2;
    /**
     * 订单状态 客服审核通过
     */
    public static final int STATUS_GENERATE_REFUND = 3;
    /**
     * 订单状态 生成退款单
     */
    public static final int STATUS_COMPLETE = 4;
    /**
     * 订单状态 已取消
     */
    public static final int STATUS_CANCEL = 5;
    private static final long serialVersionUID = -7005881775487424507L;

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
     * 退货单号
     */
    private String returnOrderSn;

    /**
     * 订单来源 0:主动退货（客服创建）1：拒收（南芯创建）
     */
    @Dict(type = "return_order_source")
    private Integer orderSource;

    /**
     * 订单状态 0:待审核 1:客服审核不通过 2:客服审核通过 3:生成退款单 4:已完成
     */
    @Dict(type = "return_order_status")
    private Integer status;

    /**
     * 客服备注
     */
    private String remark1;

    /**
     * 仓库备注
     */
    private String remark2;


}
