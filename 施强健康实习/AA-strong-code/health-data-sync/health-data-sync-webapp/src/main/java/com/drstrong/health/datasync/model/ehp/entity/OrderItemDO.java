package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <pre>
 *   订单明细
 * </pre>
 *
 * @author zhouyanxin
 * @date 2019/1/11 下午11:19
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("e_order_item")
public class OrderItemDO implements java.io.Serializable {
	private static final long serialVersionUID = -4342388008627912645L;
	/**
	 * 主键
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 订单ID
	 */
	private Long orderId;
	/**
	 * 商品ID
	 */
	private Long productId;
	/**
	 * 商品名称
	 */
	private String productName;
	/**
	 * sku id
	 */
	private Long skuId;
	/**
	 * sku 名称
	 */
	private String skuName;
	/**
	 * 商品图
	 */
	private String icon;
	/**
	 * 数量
	 */
	private Integer quantity;
	/**
	 * 售价
	 */
	private Integer salePrice;
	/**
	 * 三方药店商品进货价
	 */
	private Long purchasePrice;
	/**
	 * 处方药标识 1：处方药；2：OTC
	 */
	private Integer rx;

	private Long doctorId;

	private Long recomId;

	/**
	 * 药品属性，1常用药，2特效药
	 */
	private Integer medicineAttributeId;
	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 创建人
	 */
	private String createdBy;

	/**
	 * 修改时间
	 */
	private Date changedAt;

	/**
	 * 修改人
	 */
	private String changedBy;

	/**
	 * 乐观锁
	 */
	private Integer version;
}
