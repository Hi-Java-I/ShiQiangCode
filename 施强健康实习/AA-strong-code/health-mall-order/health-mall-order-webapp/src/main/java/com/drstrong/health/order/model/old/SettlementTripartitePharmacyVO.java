package com.drstrong.health.order.model.old;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "SettlementTripartitePharmacyVO", description = "引入三方药房后购物车结算信息")
public class SettlementTripartitePharmacyVO {

    @ApiModelProperty(value = "商品列表")
    private List<CartTripartiteProductVO> products;


    @ApiModelProperty(value = "配送方式")
    private String shippingMethod;

    @ApiModelProperty(value = "支持发票类型")
    private List<SettlementInvoiceVO> invoices;

    @ApiModelProperty(value = "价格信息")
    private PriceVO price;


    @ApiModelProperty(value = "此次请求唯一标识,时间戳")
    private String uniquelyIdentifies;

    @ApiModelProperty(value = "不能提交订单")
    private Boolean cannotSubmitOrder = false;

    @ApiModelProperty(value = "总共满多少包邮")
    @Fen2Yuan
    private Integer totalOrderShippingPrice;

    @ApiModelProperty
    private Long doctorId;

    public List<CartTripartiteProductVO> addProducts(List<CartTripartiteProductVO> products) {
    	if (products != null) {
    		if (CollectionUtils.isEmpty(this.products)) {
        		this.products = products;
        	} else {
        		this.products.addAll(products);
        	}
		}
    	return this.products;
    }
    
}