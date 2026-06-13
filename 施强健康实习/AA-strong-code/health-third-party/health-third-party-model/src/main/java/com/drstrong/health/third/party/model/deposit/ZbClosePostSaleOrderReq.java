package com.drstrong.health.third.party.model.deposit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description Confirmation
 * @since 2025/7/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("三方关闭售后订单请求对象")
public class ZbClosePostSaleOrderReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("单号")
    private String bill_code;

    @ApiModelProperty("客户昵称")
    private String customer_nick;

    @ApiModelProperty("店铺昵称,对应万里牛erp中的店铺账号ID")
    private String shop_nick;

    @ApiModelProperty("仓库编码")
    private String storage_code;

    @ApiModelProperty("明细集合")
    private List<ZbThirdReturnDetail> details;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("明细")
    public static class ZbThirdReturnDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("数量")
        private Integer nums;

        @ApiModelProperty("sku编码（万里牛编码）")
        private String sku_no;
    }

}
