package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import com.naiterui.ehp.bs.cms.modules.mall.vo.PostSaleVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;
    @ApiModelProperty(value = "订单ID")
    private Long id;
    /**
     * 订单号
     */
    @ApiModelProperty(value = "选中订单ID")
    private List<Long> ids;
    @ApiModelProperty(value = "订单ID")
    private String orderSn;

    @ApiModelProperty(value = "手机号")
    private String phone;
    /**
     * 退款总额(元)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "退款总额(元)")
    private Integer salesPay;
    /**
     * 退款时间
     */
    @ApiModelProperty(value = "退款时间")
    private Date refundAt;
    /**
     * 快递公司
     */
    @ApiModelProperty(value = "物流公司")
    private String logisticsCompany;
    /**
     * 物流单号
     */
    @ApiModelProperty(value = "物流单号")
    private String deliveryId;
    /**
     * 下单用户id
     */
    @ApiModelProperty(value = "下单用户id")
    private Long userId;
    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称")
    private String userName;
    /**
     * 收货人
     */
    @ApiModelProperty(value = "收货人")
    private String receiver;

    /**
     * 仓库ID
     */
    @ApiModelProperty(value = "仓库ID")
    private Long warehouseId;
    
    /**
     * 三方药店Id
     */
    @ApiModelProperty(value = "三方药店Id")
    private Long pharmacyId;

    @ApiModelProperty(value = "订单状态：1:待付款,2:待审核,3:订单审核完成,4:库房分配完成,5:药店已接收,6:订单已发货,7:订单已签收,8:已取消")
    @Dict(type = "order_status")
    private Integer orderStatus;
    /**
     * 是否退货 0：未退货 1：退货中 2：已退货
     */
    private Integer returned;

    @ApiModelProperty(value = "支付状态(0:未支付,1:已支付,2:退款)")
    @Dict(type = "pay_order_status")
    private Integer payStatus;

    @Dict(type = "pay_type")
    @ApiModelProperty(value = "支付类型(1:微信支付,2:货到付款) 描述使用 payTypeDescribe")
    private Integer payType;
    /**
     * 流水号
     */
    @ApiModelProperty(value = "流水号")
    private String channelTradeSn;

    @ApiModelProperty(value = "支付渠道 1 微信 2 宁波银行")
    private Integer channelType;

    @ApiModelProperty(value = "取消原因：0:未取消,1:未支付取消,2:支付后取消3:确认后取消,4:测试订单")
    private Integer cancelReason;
    /**
     * 商品总价(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "商品总价")
    private Integer totalAmount;
    /**
     * 实付(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "实付")
    private Integer realPay;
    /**
     * 邮费(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "邮费")
    private Integer freight;
    /**
     * 优惠券抵扣(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "优惠券抵扣")
    private Integer couponPay;
    /**
     * 是否需要发票(0:不需要,1:需要)
     */
    @ApiModelProperty(value = "是否需要发票(0:不需要,1:需要)")
    private Integer needInvoice;
    /**
     * 发票抬头
     */
    @ApiModelProperty(value = "发票抬头")
    private String invoiceTitle;
    /**
     * 发票明细
     */
    @ApiModelProperty(value = "发票明细")
    private String invoiceContent;
    /**
     * 发票邮箱
     */
    @ApiModelProperty(value = "发票邮箱")
    private String invoiceEmail;
    /**
     * 发票电话
     */
    @ApiModelProperty(value = "发票电话")
    private String invoicePhone;
    /**
     * 发票税号
     */
    @ApiModelProperty(value = "发票税号")
    private String invoiceTaxNo;
    /**
     * 拣货人
     */
    @ApiModelProperty(value = "拣货人")
    private String pickupMan;
    /**
     * 发货时间
     */
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
    /**
     * 支付时间
     */
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    /**
     * 发货时间
     */
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeFrom;
    /**
     * 发货时间
     */
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeTo;
    /**
     * 支付时间
     */
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeFrom;
    /**
     * 支付时间
     */
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeTo;
    /**
     * 退款时间
     */
    @ApiModelProperty(value = "退款时间")
    private String refundAtFrom;
    /**
     * 退款时间
     */
    @ApiModelProperty(value = "退款时间")
    private String refundAtTo;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtFrom;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtTo;

    /**
     * 订单备注
     */
    @ApiModelProperty(value = "订单备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    @ApiModelProperty(value = "订单ID")
    private String changedBy;

    /**
     * 收货地址信息
     */
    @ApiModelProperty(value = "收货地址信息")
    private OrderUserVO orderUser;

    /**
     * 商品信息
     */
    @ApiModelProperty(value = "商品信息")
    private List<OrderItemVO> orderItems;

    @ApiModelProperty(value = "订单操作日志")
    private List<OrderLogVO> logs;
    @ApiModelProperty(value = "售后信息")
    private  PostSaleVO  postSale;
    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生ID")
    private String docId;

    @ApiModelProperty(value = "处方ID")
    private Long recomId;
    @ApiModelProperty(value = "1 西医处方 2 中医处方 3 商品")
    private Integer recomType;
    @ApiModelProperty(value = "中药材列表")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "剂型")
    private String dosageType;
    @ApiModelProperty(value = "用法用量")
    private String usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    /**
     * 处方编号(现商品使用)
     */
    @ApiModelProperty(value = "处方编号(现商品使用)")
    private String serialNumber;

    /**
     * 开票正票票状态
     */
    @ApiModelProperty(value = "开票正票票状态 （2:开票中,3:开票成功,4开票失败 默认为空）")
    private Integer invoiceStatus;

    /**
     * 开票红票状态 （2:开票中,3:开票成功,4开票失败 默认为空）
     */
    @ApiModelProperty(value = "开票红票状态 （2:开票中,3:开票成功,4开票失败 默认为空）")
    private Integer invoiceRefundStatus;

    /**
     * 互联网医院Id
     */
    private Integer agencyId;
    /**
     * 互联网医院地址
     */
    private String agencyName;

    @ApiModelProperty(value = "药店或者药房id")
    private Long wpId;
    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;
    /**
     * 药店或者药房名字
     */
    @ApiModelProperty(value = "药店或者药房名字")
    private String wpName;
    @ApiModelProperty(value = "旧数据T,新数据F")
    private  String oldData;

    @ApiModelProperty(value = "处方信息(编号,ID)")
    private List<PrescriptionVO> prescriptionVOS;
    @ApiModelProperty(value = "禁止售后   true 为隐藏按钮")
    private  boolean noAfterSales;

    @ApiModelProperty("药房点评")
    private String reviewContent;

    @ApiModelProperty(value = "医保支付明细：医保支付时才返回")
    private List<PaymentHisPayDetailResponse> paymentHisPayDetail;
}

