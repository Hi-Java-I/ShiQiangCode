package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * 医助工单消息实体
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class BacklogMqMsg extends BaseMessage {

    /**
     * 待办类型 BacklogTypeEnum:
     *     CURE_RESERVE_DOCTOR(1, "BacklogCureReserveDoctor", "线下挂号预约待办"),
     *     CURE_CONSULT_DOCTOR(2, "BacklogCureConsultDoctor", "问诊待办");
     */
    private Integer backlogType;

    /**
     * 线下挂号操作类型  BacklogOperationEnum:
     *     RESERVE_SUCCESS(0,"线下挂号预约成功"),
     *     RESERVE_CONFIRM(1,"线下挂号确认预约"),
     *     RESERVE_CANCEL(2,"线下挂号取消预约单"),
     *     RESERVE_NOT_CONSULT(3,"线下挂号确认未就诊"),
     *     RESERVE_CONSULT(4,"线下挂号确认已就诊"),
     *     RESERVE_NOT_PRESCRIBE(5,"线下挂号无需开方"),
     *     RESERVE_PRESCRIBE(6,"线下挂号开具处方"),
     *     RESERVE_MODIFY(7,"线下挂号修改时间成功");
     */
    private Integer backlogOperation;

    /**
     * 预留字段，一个operation中区分不了 则用第二个 根据不同情况自定义即可
     * 待确认时需要有2个阶段  第一阶段作废（"1"）  第二阶段插入待接诊数据 （"2"）
     */
    private String operationSecond;

    /**
     * 待办人id：医生：doctorId
     */
    private Long ownerId;

    /**
     * 待办人ucId：医生：ucDoctorId
     */
    private Long ucOwnerId;

    /**
     * 待办人ucId：医生：ucDoctorId
     */
    private List<Long> ucOwnerIds;

    /**
     * 待办人类型  0：医生的待办   1 : 医助的待办
     */
    private Integer backlogOwnerType;

    /**
     * 业务类型：0：医生预约挂号  1：医生续方申请  2：正常问诊待接诊提醒  3：预约问诊待接诊提醒   4：医生的日程  101：医助的日程
     */
    private Integer businessType;

    /**
     * 优先级： 0  1  2
     */
    private Integer priority;

    /**
     * 待办状态 0：待处理  1：已处理
     */
    private Integer backlogStatus;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     */
    private Integer businessStatus;

    /**
     * 待办标题
     */
    private String backlogTitle;

    /**
     * 待办子标题
     */
    private String backlogSubTitle;

    /**
     * 待办跳转链接（三方）
     */
    private String backlogUrl;

    /**
     * 待办内容
     */
    private String backlogContent;

    /**
     * 待办对象业务id：预约记录的id
     */
    private Long businessId;

    /**
     * 待办对象账号类型：1 医生，0患者，6 bd  7 医助
     */
    private Integer backlogToIdentity;

    /**
     * 待办对象用户中心id
     */
    private Long backlogToUserId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 过期时间
     */
    private Date expiredTime;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 创建人类型 1 医生，0患者，6 bd  7 医助
     */
    private Integer createdByIdentity;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 预约单状态
     */
    private Integer reserveState;

    /**
     * 是否自动续方申请
     */
    private Boolean isAutoRequire = Boolean.FALSE;
}
