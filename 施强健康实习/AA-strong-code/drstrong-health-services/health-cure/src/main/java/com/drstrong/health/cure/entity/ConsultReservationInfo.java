package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 咨询预约信息
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("consult_reservation_info")
public class ConsultReservationInfo implements Serializable {

    /**
     * 确认状态
     */
    public static final Integer UNCONFIRMED = 0;
    public static final Integer CONFIRMED = 1;

    /**
     * 执行状态，例如电话咨询：0-未通话，1-通话中；视频咨询：0-未视频，1-视频中
     */
    public static final Integer NOT_IN_PROGRESS = 0;
    public static final Integer IN_PROGRESS = 1;

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生账户中心Id,为0表示全局默认
     */
    private Long ucDoctorId;

    /**
     * 患者账户中心Id,为0表示全局默认
     */
    private Long ucPatientId;

    /**
     * 关联问诊id
     */
    private Long consultId;

    /**
     * 就诊人id
     */
    private Long patientProfileId;

    /**
     * 就诊人姓名
     */
    private String patientName;

    /**
     * 就诊人性别
     */
    private Integer patientGender;

    /**
     * 就诊人年龄
     */
    private Integer patientAge;

    /**
     * 患者手机
     */
    private String patientPhone;

    /**
     * 就诊人名字首拼
     */
    private String patientFirstNamePinyin;

    /**
     * 就诊人名字拼音
     */
    private String patientFullNamePinyin;

    /**
     * 病情咨询id
     */
    private Long medicalConditionDescriptionId;

    /**
     * 通话时间备注
     */
    private String talkTimeRemark;

    /**
     * 期望通话开始时间
     */
    private LocalDateTime expectedStartTime;

    /**
     * 期望通话结束时间
     */
    private LocalDateTime expectedEndTime;

    /**
     * 确认状态(0:未确认 1:已确认)
     */
    private Integer confirmStatus;

    /**
     * 确认通话时间
     */
    private LocalDateTime confirmTime;

    /**
     * 实际开始时间
     */
    private LocalDateTime realStartTime;

    /**
     * 实际结束时间
     */
    private LocalDateTime realEndTime;

    /**
     * 沟通状态 0:未沟通  1:已沟通
     */
    private Integer communicationStatus;

    /**
     * 确认记录ID
     */
    private Long confirmRecordId;

    /**
     * 完成情况
     */
    private Integer completionStatus;


    /**
     * 补充说明
     */
    private String additionalNotes;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

}
