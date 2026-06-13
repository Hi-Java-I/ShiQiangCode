package com.naiterui.ehp.bs.recommend.vo.require;

import java.io.Serializable;



/**
 * 
 * @ClassName: RecdDrugItemParamVO
 * @Description: 求药明细
 * @author: chengqiang
 * @date: 2018年8月3日 下午1:37:40
 */
//@ApiModel(value = "SubRequireItemParamVO", description = "求药明细参数vo")
public class SubRequireItemParamVO implements Serializable {

	/**
	 * @fieldName: serialVersionUID
	 * @fieldType: long
	 * @Description: TODO
	 */
	private static final long serialVersionUID = -6121455446258137099L;

	/**
	 * 商品编号
	 */
//	@ApiModelProperty(value = "药品编号")
	private Long productId;

	/**
	 * 商品sku编号
	 */
//	@ApiModelProperty(value = "药品sku编号")
	private Long skuId;

	/**
	 * 商品名称
	 */
//	@ApiModelProperty(value = "药品名称")
	private String productName;

	/**
	 * 通用名
	 */
//	@ApiModelProperty(value = "药品通用名")
	private String commonName;

	/**
	 * 求药数量
	 */
//	@ApiModelProperty(value = "求药数量")
	private int quantity;

	/**
	 * 药品规格
	 */
//	@ApiModelProperty(value = "药品规格")
	private String specification;

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

	public Long getSkuId() {
		return skuId;
	}

	public void setSkuId(Long skuId) {
		this.skuId = skuId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getCommonName() {
		return commonName;
	}

	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public String getSpecification() {
		return specification;
	}

	public void setSpecification(String specification) {
		this.specification = specification;
	}


    @Override
	public String toString() {
		return "SubRequireItemParamVO [productId=" + productId + ", skuId=" + skuId + ", productName=" + productName
				+ ", commonName=" + commonName + ", quantity=" + quantity + ", specification=" + specification + "]";
	}

}
