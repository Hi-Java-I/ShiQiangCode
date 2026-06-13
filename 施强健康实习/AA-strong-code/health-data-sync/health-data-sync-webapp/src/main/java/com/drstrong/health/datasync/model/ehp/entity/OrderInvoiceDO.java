package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 订单开发票记录表
 * </p>
 *
 * @author jobob
 * @since 2020-08-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("e_order_invoice")
public class OrderInvoiceDO implements Serializable {

    private static final long serialVersionUID = 1L;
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
     * 下单用户ID
     */
    private Long userId;

    /**
     * 下单用户姓名
     */
    private String name;

    /**
     * 下单用户姓名
     */
    private String buyerName;

    /**
     * 下单用户手机号
     */
    private String phone;

    /**
     * 发票类型(1:正票,2:红票)
     */
    private Integer type;

    /**
     * 开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)
     */
    private Integer status;

    private Integer invoiceTitleType;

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
     * 接收发票邮箱
     */
    private String receiveEmail;

    /**
     * 开户银行
     */
    private String accountOpenBank;

    /**
     * 企业电话
     */
    private String businessPhone;

    /**
     * 企业地址
     */
    private String businessAddress;

    /**
     * 开票金额(分)
     */
    private Long invoiceAmount;

    /**
     * 机构id，关联cms_record_agency表
     */
    private Integer agencyId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 乐观锁
     */
    private Integer version;
}

