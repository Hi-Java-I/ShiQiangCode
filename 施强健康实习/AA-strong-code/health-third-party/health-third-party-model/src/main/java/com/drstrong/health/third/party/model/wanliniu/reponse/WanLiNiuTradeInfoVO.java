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
@ApiModel("万里牛订单对象")
public class WanLiNiuTradeInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单UID")
    private String uid;

    @ApiModelProperty("订单编号")
    private String trade_no;

    @ApiModelProperty("买家昵称")
    private String buyer;

    @ApiModelProperty("店铺名称")
    private String shop_name;

    @ApiModelProperty("单据处理状态: -3:分销商审核 -2:到账管理 -1:未付款 0:审核 1:打单配货 2:验货 3:称重 4:待发货 5：财审 8:已发货 9:成功 10:关闭 11:异常结束 12:异常处理 13:外部系统配货中 14:预售 15:打包 19:拣货")
    private Integer process_status;

    @ApiModelProperty("支付类型")
    private String pay_type;

    @ApiModelProperty("外部支付单号")
    private String pay_no;

    @ApiModelProperty("实付金额(元)")
    private BigDecimal real_payment;

    @ApiModelProperty("邮费(元)")
    private BigDecimal post_fee;

    @ApiModelProperty("总金额,包含优惠(元)")
    private BigDecimal sum_sale;

    @ApiModelProperty("付款时间")
    private Long pay_time;

    @ApiModelProperty("发货时间")
    private Long send_time;

    @ApiModelProperty("完成时间")
    private Long end_time;

    @ApiModelProperty("创建时间")
    private Long create_time;

    @ApiModelProperty("订单明细")
    private List<TradeDetailInfoVO> orders;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("订单明细")
    public static class TradeDetailInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("明细id")
        private String order_id;

        @ApiModelProperty("商品编码")
        private String sku_code;

        @ApiModelProperty("线上商品名称")
        private String oln_item_name;

        @ApiModelProperty("数量")
        private Integer size;

        @ApiModelProperty("单价(元)")
        private BigDecimal price;

        @ApiModelProperty("商品线上的图片url")
        private String item_image_url;
    }

}
