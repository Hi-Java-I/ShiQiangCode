package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import lombok.Data;

import java.util.Date;

@Data
public class ReturnGoodsOrderVO implements java.io.Serializable {
    private static final long serialVersionUID = -6369748311781047095L;
    private Long userId;

    private String userName;

    private String phone;
    /**
     * 开始时间
     */
    private String dateGte;
    /**
     * 结束时间
     */
    private String dateLte;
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
     * 快递单号
     */
    private String deliveryId;

    /**
     * 客服备注
     */
    private String remark1;

    /**
     * 仓库备注
     */
    private String remark2;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    private OrderUserVO orderUser;

}
