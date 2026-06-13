package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@TableName("service_pay_info")
public class PayInfoDO implements java.io.Serializable {

	private static final long serialVersionUID = -6722083244221397627L;
	/**
	 * 业务订单号
	 */
	private String orderSn;
	/**
	 * 支付单号
	 */
	private String tradeSn;
	/**
	 * 上游系统交易单号
	 */
	private String channelTradeSn;
	/**
	 * 订单平台
	 */
	private Integer origin;
	/**
	 * 渠道类型 1：微信
	 */
	private Integer channelType;
	/**
	 * 业务类型 1：个性自定义收费 2：图文咨询收费 3：打赏 4：视频
	 */
	private Integer type;
	/**
	 * 产品价格
	 */
	private Long price;
	/**
	 * 用户标示
	 */
	private String userId;
	/**
	 * 商品名称
	 */
	private String productName;
	/**
	 * 订单状态
	 * 1：支付
	 * 2：已支付
	 * 3：支付失败
	 * 4：支付中
	 * 5：订单已关闭
	 * 6：系统已退款
	 * 默认1
	 */
	private Integer status;
	/**
	 * 交易完成时间
	 */
	private Date payTime;
	/**
	 * 失败原因
	 */
	private String failMsg;
	/**
	 * 查询的支付状态，1：已支付， 2：支付失败
	 */
	private Integer queryStatus;
	/**
	 * 查询错误原因
	 */
	private String queryFailMsg;

	@TableId
	@ApiModelProperty(value = "主键ID(部门Id)")
	private Long id;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "创建时间")
	private Date createdAt;

	/**
	 * 创建人
	 */
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "创建人")
	private String createdBy;

	/**
	 * 修改人
	 */
	@TableField(fill = FieldFill.UPDATE)
	@ApiModelProperty(value = "修改人")
	private String changedBy;

	/**
	 * 修改时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@TableField(fill = FieldFill.UPDATE)
	@ApiModelProperty(value = "修改时间")
	private Date changedAt;

	/**
	 * 乐观锁
	 */
	@Version
	@JsonIgnore
	private Integer version;
}