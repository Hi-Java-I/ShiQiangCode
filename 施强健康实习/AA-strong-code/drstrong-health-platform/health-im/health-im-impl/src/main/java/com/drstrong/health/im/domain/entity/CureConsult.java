package com.drstrong.health.im.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 问诊
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class CureConsult extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private Integer consultType;

    /**
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3已取消
     */
    private Integer consultStatus;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private Integer creatorType;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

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
}
