package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 账单信息表
 * </p>
 *
 * @author lixing
 * @since 2021-10-12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("consult_bill")
@Builder
public class ConsultBill{

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 应付金额，单位：分
     */
    private Integer amount;

    /**
     * 实付金额，单位：分
     */
    private Integer payAmount;

    /**
     * 抵扣金额，单位：分
     */
    private Integer discountAmount;

    /**
     * 来源类型，0：正常；1：免单；2：未开启收费；3：医生主动发起
     */
    private Integer resourceType;

    /**
     * 账单创建时间
     */
    private Date createdAt;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 支付状态，0：未支付；1：已支付
     */
    private Integer payStatus;

    /**
     * 支付方式   1：余额支付；2：第三方支付；3：组合支付
     */
    private Integer payType;

    /**
     * 第三方类型   0：未知； 1：微信
     */
    private Integer thirdType;

    /**
     * 余额支付数额，单位：分
     */
    private Integer balancePay;

    /**
     * 第三方支付金额，单位：分
     */
    private Integer thirdPay;

    /**
     * 会话id(mysql)
     */
    private Long consultSessionId;


    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;
}
