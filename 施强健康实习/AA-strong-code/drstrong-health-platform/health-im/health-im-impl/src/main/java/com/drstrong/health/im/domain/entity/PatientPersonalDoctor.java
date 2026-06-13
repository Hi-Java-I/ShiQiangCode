package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 私人医生记录。患者扫医生二维码后申请该医生为自己的私人医生时，记录该数据。患者端获取私人医生列表、医生端获取患者列表、后
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Data
public class PatientPersonalDoctor {

    private static final long serialVersionUID = 1L;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 关系创建时间
     */
    private Date createAt;

    /**
     * 来源(0:公众号,1:互联网医院,2:推荐咨询活动,3:患者找医生,4:场景二维码)
     */
    private Integer source;

    /**
     * 医患关系状态 0：正常 ，1：删除
     */
    private Integer relationFlag;

    /**
     * 操作医患关系时间
     */
    private Date operateDate;

    /**
     * 授权医助0:禁止，1:允许
     */
    private Integer authorizeStatus;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;

    /**
     * 标识是否创建群聊 默认0为未创建， 1为已创建 2为禁言成功 3 为自己删除自己的情况 无法禁言
     */
    private Integer flag;

}
