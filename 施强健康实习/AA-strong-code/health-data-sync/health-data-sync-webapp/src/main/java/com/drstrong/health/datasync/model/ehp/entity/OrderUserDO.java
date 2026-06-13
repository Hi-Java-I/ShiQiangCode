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
 *      订单用户表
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
@TableName("e_order_user")
public class OrderUserDO implements java.io.Serializable {

	private static final long serialVersionUID = -7760777359858081563L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 订单ID
	 */
	private Long orderId;
	/**
	 * 订单类型 0:购物订单  1:退货订单
	 */
	private Integer type;
	/**
	 * 收货人
	 */
	private String receiver;
	/**
	 * 省
	 */
	private String provice;
	/**
	 * 市
	 */
	private String city;
	/**
	 * 县
	 */
	private String country;

	/**
	 * 城市ID
	 */
	private Long cityId;

	/**
	 * 详细地址
	 */
	private String address;
	/**
	 * 邮编
	 */
	private String zipcode;
	/**
	 * 电话
	 */
	private String phone;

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
