package com.drstrong.health.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车商品
 *
 * @author liuqiuyi
 * @date 2021/12/22 13:51
 */
@Data
@ApiModel("购物车商城商品返回值")
public class ShopCartProductDTO implements Serializable {
	private static final long serialVersionUID = -4163953925342691175L;

	@ApiModelProperty("商城购物车 id")
	private Long shopCartId;

	@ApiModelProperty("用户 id")
	private Long userId;

	@ApiModelProperty("商品编码")
	private String spuCode;

	@ApiModelProperty("商品 sku 编码")
	private String skuCode;

	@ApiModelProperty("购物车中的商品数量")
	private Integer byCount;

	@ApiModelProperty("商品名称")
	private String productName;

	@ApiModelProperty("店铺 id")
	private Long storeId;

	@ApiModelProperty("店铺名称")
	private String storeName;

	@ApiModelProperty("规格值")
	private String packValue;

	@ApiModelProperty("商品主图")
	private String masterImageUrl;

	@ApiModelProperty("价格")
	private BigDecimal price;

	/**
	 * 上下架状态
	 * <p>
	 * {@link com.drstrong.health.product.model.enums.UpOffEnum}
	 */
	@ApiModelProperty("上下架状态")
	private Integer upOffStatus;

	@ApiModelProperty("库存数")
	private Integer stockNum;

	@ApiModelProperty("创建时间")
	private LocalDateTime createTime;
}
