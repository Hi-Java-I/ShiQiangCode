package com.drstrong.health.third.party.model.deposit;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("三方售后订单推送请求对象")
public class ThirdPostSaleOrder implements Serializable {

    private static final long serialVersionUID = 2924285698717273483L;

    @ApiModelProperty("单据id")
    private String billid;

    @ApiModelProperty("单据号")
    private String billcode;

    @ApiModelProperty("明细数")
    private Integer itemcount;

    @ApiModelProperty("店铺名称")
    private String shopName;

    @ApiModelProperty("买家姓名")
    private String linkman;

    @ApiModelProperty("订单明细")
    private List<ThirdPostSaleOrderDetail> detail;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("订单明细")
    public static class ThirdPostSaleOrderDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("明细id")
        private String itemid;

        @ApiModelProperty("商品编码")
        private String goodscode;

        @ApiModelProperty("商品名称")
        private String goodsname;

        @ApiModelProperty("数量")
        private BigDecimal amount;

        @ApiModelProperty("价格")
        private BigDecimal price;

        @ApiModelProperty("金额")
        private BigDecimal sums;

        @ApiModelProperty("原订单号")
        private String srcbillcode;

        @ApiModelProperty("退单时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime maketime;

        @ApiModelProperty("退单原因")
        private String reason;

    }
}
