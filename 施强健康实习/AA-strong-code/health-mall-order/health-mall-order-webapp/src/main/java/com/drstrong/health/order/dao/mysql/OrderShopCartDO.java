package com.drstrong.health.order.dao.mysql;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 购物车 DO
 *
 * @author liuqiuyi
 * @date 2021/12/21 16:58
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@TableName("oms_order_shop_cart")
public class OrderShopCartDO implements Serializable {

	private static final long serialVersionUID = 127309927170276211L;
	/**
	 * 自增主键 id
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 用户 id
	 */
	private Long userId;

	/**
	 * 业务id，根据业务类型区分（可能为处方id、商品 skuId、健康辅助方id）
	 */
	private Long businessId;

	/**
	 * 业务类型(处方类型，1-西药 2-中药 3-健康辅助方)
	 */
	private Integer businessType;

	/**
	 * 购买的商品数量
	 */
	private Integer byCount;

	/**
	 * 0-未删除，1-已删除
	 */
	@TableLogic
	private Integer delFlag;

	/**
	 * 乐观锁
	 */
	@Version
	private Integer version;

	/**
	 * 创建人 id
	 */
	private String createdBy;

	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createdAt;

	/**
	 * 更新人 id
	 */
	private String changedBy;

	/**
	 * 更新人时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime changedAt;

	/**
	 * 失效时间
	 */
	private Date expireAt;

	/**
	 * 店铺id (处方记为agencyId)
	 */
	private Long storeId;

	public OrderShopCartDO(Long userId, Long businessId, Integer businessType, Integer byCount) {
		this.userId = userId;
		this.businessId = businessId;
		this.businessType = businessType;
		this.byCount = byCount;
		this.createdBy = userId.toString();
		this.changedBy = userId.toString();
		LocalDateTime now = LocalDateTime.now();
		this.createdAt = now;
		this.changedAt = now;
	}
}
