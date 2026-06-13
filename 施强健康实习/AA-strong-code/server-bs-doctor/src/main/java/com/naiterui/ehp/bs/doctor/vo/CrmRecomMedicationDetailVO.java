package com.naiterui.ehp.bs.doctor.vo;

public class CrmRecomMedicationDetailVO {

	// 药品ID
	private Long productId;
	// 商品SKU
    private Long skuId;
	// 商品名
	private String productName;
	// 通用名
	private String commonName;
    // 规格
    private String spec;
	// 推荐数量
	private int quantity;
	// 用法用量
	private String usage;

	public String getSpec() {
		return spec;
	}

	public void setSpec(String spec) {
		this.spec = spec;
	}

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

	public String getUsage() {
		return usage;
	}

	public void setUsage(String usage) {
		this.usage = usage;
	}

	

}
