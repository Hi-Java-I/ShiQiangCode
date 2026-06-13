package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 订单开发票记录表
 * @createTime 2021/12/27 20:44
 * @since
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_invoice")
public class OrderInvoiceDO implements Serializable {

    private static final long serialVersionUID = -3127286825980373309L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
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
     * 调用诺诺的订单号
     */
    private String nuonuoOrderSn;


    /**
     * 开票金额
     */
    private Integer invoiceAmount;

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
     * 失效状态
     */
    private Integer expireStatus;


    /**
     * 开票时间
     */
    private Date issueTime;

    /**
     * 抬头类型：0个人或事业单位，1企业
     */
    private Integer invoiceTitleType;

    /**
     * 接受发票邮箱
     */
    private String receiveEmail;

    /**
     * 企业地址
     */
    private String businessAddress;

    /**
     * 企业电话
     */
    private String businessPhone;

    /**
     * 开户银行
     */
    private String accountOpenBank;


    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;
}
