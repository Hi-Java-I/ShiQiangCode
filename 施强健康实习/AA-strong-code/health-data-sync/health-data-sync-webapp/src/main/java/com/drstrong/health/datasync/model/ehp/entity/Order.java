package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;


/**
 * <pre>
 *    订单表
 * </pre>
 * e_order
 *
 * @author zhouyanxin
 * @date 2019/1/11 下午11:19
 * @since 1.0.0
 */
@Data
@Accessors(chain = true)
@TableName("e_order")
public class Order implements java.io.Serializable {
	private static final long serialVersionUID = 6514609862376473648L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 订单号
	 */
	private String orderSn;

	/**
	 * 父订单号
	 */
	private String parentOrderSn;

	/**
	 * 下单用户id
	 */
	private Long userId;

	/**
	 * 用户中心的患者用户id
	 */
	private Long ucPatientId = 0L;
	/**
	 * 仓库ID(内部药房)
	 */
	private Long warehouseId;
	/**
	 * 实付
	 */
	private Long pharmacyId;
	/**
	 * 订单状态(1:待付款,2:待审核,3:订单审核完成,4:库房分配完成,5:药店已接收,6:订单已发货,7:订单已签收,8:已取消)
	 */
	private Integer orderStatus;
	/**
	 * 支付状态(0:未支付,1:已支付,2:退款)
	 */
	private Integer payStatus;
	/**
	 * 支付类型(1:微信支付,2:货到付款)
	 */
	private Integer payType;
	/**
	 * 取消原因(0:未取消,1:未支付取消,2:支付后取消3:确认后取消,4:测试订单)
	 */
	private Integer cancelReason;
	/**
	 * 商品总价(分)
	 */
	private Integer totalAmount;
	/**
	 * 实付(分)
	 */
	private Integer realPay;
	/**
	 * 邮费(分)
	 */
	private Integer freight;
	/**
	 * 优惠券抵扣(分)
	 */
	private Integer couponPay;
	/**
	 * 是否需要发票(0:不需要,1:需要)
	 */
	private Integer needInvoice;
	/**
	 * 发票抬头
	 */
	private String invoiceTitle;
	/**
	 * 发票明细
	 */
	private String invoiceContent;
	/**
	 * 发票邮箱
	 */
	private String invoiceEmail;
	/**
	 * 发票电话
	 */
	private String invoicePhone;
	/**
	 * 发票税号
	 */
	private String invoiceTaxNo;
	/**
	 * 拣货人
	 */
	private String pickupMan;
	/**
	 * 发货时间
	 */

	private Date sendTime;
	/**
	 * 订单完成时间
	 */
	private Date completedTime;

	/**
	 * 订单备注
	 */
	private String remark;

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
	/**
	 * 处方类型：1 西药处方 2 中药处方
	 */
	private Integer recomType;
	/**
	 * 剂量类型：1 颗粒剂量 2 饮片剂量（中药一期只用1）
	 */
	private Integer dosageType;
	/**
	 * 帖数
	 */
	private Integer postsNum;
	/**
	 * 开方金额
	 */
	private Long prescriptionAmount;
	/**
	 * 制作费
	 */
	private Long productCostAmount;
	/**
	 * 处方ID
	 */
	private Long recomId;
	/**
	 * 医生ID
	 */
	private Long doctorId;
	/**
	 * 用户中心的医生用户id
	 */
	private Long ucDoctorId = 0L;
	/**
	 * 是否退货（0：未退货 1:退货中 2：已退货）
	 */
	private Integer returned;
	/**
	 * 机构id，关联cms_record_agency表 1:海南 2：桐庐
	 */
	private Integer agencyId;

	/**
	 * 是否开电子发票
	 */
	private Integer isElectronicInvoice;

	/**
	 * 开票正票票状态 （2:开票中,3:开票成功,4开票失败 默认为空）
	 */
	private Integer invoiceStatus;

	/**
	 * 开票红票状态 （2:开票中,3:开票成功,4开票失败 默认为空）
	 */
	private Integer invoiceRefundStatus;

	/**
	 * 开票购方电话
	 */
	private String buyerTel;

	/**
	 * 开票购方地址
	 */
	private String buyerAddress;

	/**
	 * 开票购方银行账号及开户行地址
	 */
	private String buyerAccount;

	/**
	 * 地址库ID
	 */
	private Long shippingId;

	/**
	 * 患者删除标识 1- 已删除 0-未删除
	 */
	private Integer patientDelFlag = 0;

	/**
	 * 订单点评
	 */
	private String reviewContent;
}
