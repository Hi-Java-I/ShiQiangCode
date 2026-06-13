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
 * 问诊、问诊订单临时关联
 * </p>
 *
 * @author zkp
 * @since 2022-11-26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("cure_consult_order_relation")
@Builder
public class CureConsultOrderRelation {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.ID_WORKER)
    private Long id;
//    /**
//     * 群组id
//     */
//    private String groupId;

    /**
     * 问诊类型：问诊类型：0图文问诊、1音视频问诊 2电话问诊
     */
    private Integer consultType;

    /**
     * 问诊来源：0：在线问诊  1：预约挂号 6是医生主动续方，7是患者申请续方
     */
    private Integer consultSource;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
     */
    private Integer consultStatus;

    /**
     * 发起人类型：0患者发起、1医生发起、2医助发起
     */
    private Integer creatorType;

    /**
     * 医生用户中心id
     */
    private Long doctorId;

    /**
     * 患者用户中心id
     */
    private Long patientId;

    /**
     * 医助id
     */
    private Long doctorAssistantId;

    /**
     * 开始时间（付费从支付成功算起；免费和创建时间相同）
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 是否免费：0是、1否
     */
    private Integer free;

    /**
     * 价格，以分为单位
     */
    private Integer price;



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
     * 支付时间
     */
    private Date payTime;

    /**
     * 取消时间
     */
    private Date cancelTime;

    /**
     * 患者旧id
     */
    private Long oldPatientId;


    /**
     * 互联网医院id：1海南、2桐庐
     */
    private Integer agencyId;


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
