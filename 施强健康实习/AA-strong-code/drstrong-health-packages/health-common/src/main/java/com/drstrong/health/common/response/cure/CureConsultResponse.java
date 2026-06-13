package com.drstrong.health.common.response.cure;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 问诊信息response
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:30 2024/9/5
 * @Description：问诊信息response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class CureConsultResponse {
    /**
     * 主键id
     */
    private Long id;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 问诊类型：问诊类型：0图文问诊、1音视频问诊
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
     * 退款标识 0-未退款 1-退款
     */
    private Integer refundStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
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
    private Integer deleteFlag;

    /**
     * 患者旧id
     */
    private Long oldPatientId;

    /**
     * 互联网医院id：1海南、2桐庐
     */
    private Integer agencyId;


    /**
     * 原始配置次数(-1表示无限次)
     */
    private Long originalTimes;

    /**
     * 剩余次数(-1表示无限次)
     */
    private Long remainTimes;

    /**
     * 问诊时长,以分为单位
     */
    private Long duration;
}
