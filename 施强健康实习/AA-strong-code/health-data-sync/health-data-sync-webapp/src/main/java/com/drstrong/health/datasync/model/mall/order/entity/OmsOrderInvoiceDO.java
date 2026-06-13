package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 订单开发票记录表
 * @createTime 2021/12/27 20:44
 * @since
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order_invoice")
public class OmsOrderInvoiceDO implements Serializable {

    private static final long serialVersionUID = -3127286825980373309L;

    /**
     * id
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 下单用户ID
     */
    private Long userId;

    /**
     * 下单用户姓名
     */
    private String userName;

    /**
     * 下单用户姓名
     */
    private String buyerName;

    /**
     * 下单用户手机号
     */
    private String userPhone;

    /**
     * 发票类型(1:正票,2:红票)
     */
    private Integer invoiceType;

    /**
     * 开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)
     */
    private Integer invoiceStatus;

    /**
     * 发票抬头，企业发票时填写企业名称
     */
    private String invoiceTitle;

    /**
     * 抬头类型：0个人或事业单位，1企业
     */
    private Integer invoiceTitleType;

    /**
     * 购方发票税号 购方税号（企业要填，个人可为空）
     */
    private String invoiceTaxNo;

    /**
     * 购方电话
     */
    private String buyerTel;

    /**
     * 购方地址
     */
    private String buyerAddress;

    /**
     * 购方银行账号及开户行地址
     */
    private String buyerAccount;

    /**
     * 第三方开票提交申请结果描述
     */
    private String applyResultMsg;

    /**
     * 查询第三方开票结果描述
     */
    private String resultMsg;

    /**
     * 诺诺扫码开票url地址
     */
    private String applyUrl;

    /**
     * 查看诺诺发票url地址
     */
    private String resultUrl;

    /**
     * 开正票时第三方返回的发票代码
     */
    private String invoiceCode;

    /**
     * 开票时第三方返回的发票号码
     */
    private String invoiceNum;

    /**
     * 开票时第三方返回的发票流水号,发票流水号是唯一的
     */
    private String invoiceSerialNum;

    /**
     * 开票时第三方返回的发票pdf地址
     */
    private String invoiceFileUrl;

    /**
     * 企业电话
     */
    private String businessPhone;

    /**
     * 企业地址
     */
    private String businessAddress;

    /**
     * 开户银行
     */
    private String accountOpenBank;

    /**
     * 接收发票邮箱
     */
    private String receiveEmail;

    /**
     * 调用开票三方的订单号
     */
    private String nuonuoOrderSn;

    /**
     * 失效状态 1-有效 0-失效'
     */
    private Integer expireStatus;

    /**
     * 开票金额(分)
     */
    private Long invoiceAmount;

    /**
     * 开票时间
     */
    private LocalDateTime issueTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
