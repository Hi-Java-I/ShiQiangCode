package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 计划/问卷实际推送明细表
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
@Data
@TableName("dr_survey_send")
public class SurveySendEntity implements Serializable {


    /**
     * 推送状态：待推送
     */
    public static final Integer STATUS_INIT = 0;
    /**
     * 推送状态：已推送
     */
    public static final Integer STATUS_SENDED = 1;
    /**
     * 推送状态：已填写
     */
    public static final Integer STATUS_ANSWERED = 2;
    /**
     * 推送状态：已指导
     */
    public static final Integer STATUS_GUIDED = 3;
    /**
     * 推送状态：已完成
     */
    public static final Integer STATUS_FINISH = 4;

    /**
     * 表单类型：随访计划问卷
     */
    public static final int SURVEY_TYPE_PLAN = 1;
    /**
     * 表单类型：直推问卷
     */
    public static final int SURVEY_TYPE_FORM = 2;

    /** 发送类型：手动 */
    public static final Integer SEND_METHOD_MANUAL = 0;


    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 问卷ID
     */
    private Long surveyId;

    /**
     * 推送状态0:待推送，1:已推送
     */
    private Integer status;

    /**
     * 计划ID
     */
    private Long planId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;


    /**
     *  就诊人ID
     */
    private Long patientProfileId;

    /**
     * 发送时间
     */
    private Date sendAt;

    /**
     * 推荐ID
     */
    private Long recomId;

    /**
     * consult_session关联主键ID
     */
    private Long sessionId;

    /**
     * 计划执行日信息(T+?)
     */
    private Integer planDay;

    /**
     * 执行计划的第几次(按照当前最新计划的第几次计算)
     */
    private Integer planNumber;

    /**
     * 计划/问卷推送记录表ID
     */
    private Long planSendId;

    /**
     * 填写时间
     */
    private Date writingAt;

    /**
     * 会话结束时间/订单签收时间，计划执行发送问卷的基准时间
     */
    private Date referenceAt;

    /**
     * 问卷金数据链接
     */
    private String surveyUrl;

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
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 锁
     */
    private Integer version;

    /**
     * 随访量表名称
     */
    private String surveyName;

    /**
     * 随访量表类型：0-老问卷，1-新问卷
     */
    private Integer surveyType;

    /**
     * 发送方式：0手动，1自动
     */
    private Integer sendMethod;

    /**
     * 健康管家ID
     */
    private Long businessId;

    /**
     * 发送人姓名
     */
    private String sendPerson;

    /**
     * 随访量表回答总分
     */
    private Integer surveyScore;

    /**
     * 指导建议
     */
    private String guidance;

    /**
     * 指导时间
     */
    private Date guideAt;

    /**
     * 填写随访量表开始时间
     */
    private Date writingStart;


    private Long ucPatientId;

    private Long ucDoctorId;

    private Long ucAssistantId;

    /**
     * 医助随访计划Id：随访子计划ID
     */
    private Long adPlanId;

    @ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
    private Integer surveySource;

    /**
     * 构建上传人类型
     */
    public Integer getUpLoadType() {
        if (Objects.nonNull(this.ucAssistantId) && !Objects.equals(this.ucAssistantId, 0L)) {
            return AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
        } else if (Objects.nonNull(this.businessId) && !Objects.equals(this.businessId, 0L)) {
            return AccountTypeEnum.ASSISTANT.getValue();
        }
        return AccountTypeEnum.DOCTOR.getValue();
    }

    /**
     * 构建上传人id
     */
    public Long getUpLoadId() {
        if (Objects.nonNull(this.ucAssistantId) && !Objects.equals(this.ucAssistantId, 0L)) {
            return this.getUcAssistantId();
        } else if (Objects.nonNull(this.businessId) && !Objects.equals(this.businessId, 0L)) {
            return this.getBusinessId();
        }
        return this.getUcDoctorId();
    }
}
