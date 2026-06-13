package com.naiterui.ehp.bs.recommend.bean;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_health_prescription_detail")
public class DrHealthPrescriptionDetail extends BaseEntity {
    /**
     * 健康辅助方ID
     */
	@Column(name = "prescription_id")
    private Long prescriptionId;
    /**
     * 商品ID
     */
	@Column(name = "product_id")
    private Long productId;
    /**
     * skuId
     */
	@Column(name = "sku_id")
    private Long skuId;
    /**
     * 商品名
     */
	@Column(name = "sku_name")
    private String skuName;
    /** 
     * 商品数量
     */
	@Column(name = "quantity")
    private Integer quantity;
	/**
	 * sku售价
	 */
	@Column(name = "sale_price")
    private Integer salePrice;

    /**
     * 店铺id（自营为0）
     */
	@Column(name = "store_id")
	private Long storeId;

    /**
     * 套餐编码
     */
    @Column(name = "activity_code")
    private String activityCode;

    /**
     * 处方sku参与的活动标识 0-未参加活动 1-单品套餐
     */
    @Column(name = "activity_type")
    private int activityType;

}
