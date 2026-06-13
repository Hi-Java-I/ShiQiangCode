package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * <p>
 * 问诊订单
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("cure_consult_order")
@Builder
public class CureConsultOrder {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.ID_WORKER)
    private Long id;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 应付金额，以分为单位
     */
    private Integer shouldPayAmount;

    /**
     * 优惠金额，以分为单位
     */
    private Integer discountAmount;

    /**
     * 支付状态：0待支付、1支付成功、2支付失败、3取消支付
     */
    private Integer payStatus;

    /**
     * 支付方式：0微信、1支付宝、10服务包权益
     */
    private Integer payWay;

    /**
     * 订单类型：0普通订单 5诊疗服务费订单
     */
    private Integer orderType;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 取消时间
     */
    private Date cancelTime;

    /**
     * 提醒标识： 0 否 ， 1 是
     */
    private Integer remindFlag;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记  1表示已删除
     */
    @TableLogic
    private Integer deleteFlag;

}
