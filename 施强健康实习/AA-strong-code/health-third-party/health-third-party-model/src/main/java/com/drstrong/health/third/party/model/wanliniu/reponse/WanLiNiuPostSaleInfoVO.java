package com.drstrong.health.third.party.model.wanliniu.reponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author huangpeng
 * @description WanLiNiuTradeInfoVO
 * @since 2025/7/7
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel("万里牛售后订单对象")
public class WanLiNiuPostSaleInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("售后编号")
    private String bill_code;

    @ApiModelProperty("订单ID")
    private String uid;

    @ApiModelProperty("订单编号")
    private String trade_code;

    @ApiModelProperty("买家昵称")
    private String buyer;

    @ApiModelProperty("店铺编号")
    private String shop_nick;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("应退金额")
    private BigDecimal refundable;

    @ApiModelProperty("退款金额")
    private BigDecimal oln_total_pay;

    @ApiModelProperty("退款时间")
    private Long refund_time;

    @ApiModelProperty("创建时间")
    private Long create_time;

    @ApiModelProperty("退回原因")
    private String reason;

    @ApiModelProperty("售后明细")
    private List<PostSaleDetailInfoVO> items;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("售后明细")
    public static class PostSaleDetailInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("售后明细UID")
        private String tp_off_id;

        @ApiModelProperty("商品编码")
        private String sku_code;

        @ApiModelProperty("原订单号")
        private String original_trade_code;

        @ApiModelProperty("商品名称")
        private String item_name;

        @ApiModelProperty("数量")
        private Integer size;

        @ApiModelProperty("折后单价(元)")
        private BigDecimal discount_unit_price;

        @ApiModelProperty("应退金额(元)")
        private BigDecimal receivable_fee;

        @ApiModelProperty("售后明细总金额(元)")
        private BigDecimal payment;
    }

}
