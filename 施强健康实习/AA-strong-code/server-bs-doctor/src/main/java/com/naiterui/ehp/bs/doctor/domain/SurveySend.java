package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

/**
 * 随访量表推送记录表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "dr_survey_send")
@TableName("dr_survey_send")
public class SurveySend extends BaseEntity {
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
     * 表单类型：随访计划问卷
     */
    public static final int SURVEY_TYPE_PLAN = 1;
    /**
     * 表单类型：直推问卷
     */
    public static final int SURVEY_TYPE_FORM = 2;

	/**
	 * 活动类型：临观
	 */
	public static final int ACTITITY_TYPE_Y = 1;
	/**
	 * 活动类型：非临观
	 */
	public static final int ACTITITY_TYPE_N = 0;
    /**
     * 随访量表ID
     */
	@Column(name = "survey_id")
    private Long surveyId;
	/**
	 * 随访量表名称
	 */
	@Column(name = "survey_name")
	private String surveyName;


    /**
     *  就诊人ID
     */
    @Column(name = "patient_profile_id")
    private Long patientProfileId;

	/**
	 * 随访量表地址
	 */
	@Column(name = "survey_url")
    private String surveyUrl;
	/**
	 * 随访量表类型：0-老问卷，1-新问卷
	 */
	@Column(name = "survey_type", length = 1)
    private Integer surveyType;

	/**
     * 医生ID
     */
	@Column(name = "doctor_id")
    private Long doctorId;
    /**
     * 患者ID
     */
	@Column(name = "patient_id")
    private Long patientId;
    /**
     * 健康管家ID
     */
	@Column(name = "business_id")
    private Long businessId;

	/**
     * 推送状态0:待推送，1:已推送，2:已提交，3:已指导
     */
	@Column(name = "status", length = 1)
    private Integer status;
	/**
     * 发送人姓名
     */
    @Column(name = "send_person")
    private String sendPerson;
	/**
     * 发送方式：0手动，1自动
     */
    @Column(name = "send_method")
    private Integer sendMethod;
    /**
     * 发送时间
     */
	@Column(name = "send_at")
    private Date sendAt;

	/**
     * 计划ID
     */
    @Column(name = "plan_id")
    private Long planId;
    /**
     * 计划执行日信息(T+?)
     */
	@Column(name = "plan_day")
    private Integer planDay;
    /**
     * 执行计划的第几次(按照当前最新计划的第几次计算)
     */
	@Column(name = "plan_number")
    private Integer planNumber;
    /**
     * 计划/问卷推送记录表ID
     */
	@Column(name = "plan_send_id")
    private Long planSendId;
    /**
     * 推荐ID
     */
	@Column(name = "recom_id")
    private Long recomId;
    /**
     * consult_session ID
     */
	@Column(name = "session_id")
    private Long sessionId;

	/**
	 * 随访量表回答总分
	 */
	@Column(name = "survey_score")
	private Integer surveyScore;
	/**
     * 填写开始时间
     */
	@Column(name = "writing_start")
    private Date writingStart;
    /**
     * 填写时间
     */
	@Column(name = "writing_at")
    private Date writingAt;
    /**
     * 会话结束时间/订单签收时间，计划执行发送问卷的基准时间
     */
	@Column(name = "reference_at")
    private Date referenceAt;
	/**
	 * 指导建议
	 */
	@Column(name = "guidance")
	private String guidance;
	/**
	 * 指导时间
	 */
	@Column(name = "guide_at")
	private Date guideAt;

	@Column(name = "uc_patient_id")
	private Long ucPatientId = 0L;

	@Column(name = "uc_doctor_id")
	private Long ucDoctorId = 0L;

	@Column(name = "uc_assistant_id")
	private Long ucAssistantId = 0L;

	@Column(name = "activity_flag", columnDefinition = "tinyint")
	private Integer activityFlag = 0;

	@Column(name = "ad_plan_id")
	private Long adPlanId = 0L;

	@Column(name= "on_line")
	private Integer onLine = 0;

	@ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
	@Column(name = "survey_source")
	private Integer surveySource;

	@ApiModelProperty("类型 0：普通量表，1图片量表")
	@Column(name = "survey_shape")
	private Integer surveyShape;

	@ApiModelProperty("提交人类型 1患者 2医生 3bd 4医助")
	@Column(name = "submit_person_type")
	private Integer submitPersonType;

	@ApiModelProperty("提交人id")
	@Column(name = "submit_person_id")
	private Long submitPersonId;

	@ApiModelProperty("发送人类型 0系统 1患者 2医生 3bd 4医助")
	@Column(name = "send_person_type")
	private Integer sendPersonType;

	@ApiModelProperty("发送人id")
	@Column(name = "send_person_id")
	private Long sendPersonId;

	public void setRecomId(Long recomId) {
		if (recomId == null) {
			recomId = 0L;
		}
		this.recomId = recomId;
	}

	public void setActivityFlag(Integer activityFlag) {
		if (activityFlag == null) {
			activityFlag = 0;
		}
		this.activityFlag = activityFlag;
	}

	public void setAdPlanId(Long adPlanId) {
		if (adPlanId == null) {
			adPlanId = 0L;
		}
		this.adPlanId = adPlanId;
	}

	public void setOnLine(Integer onLine) {
		if (onLine == null) {
			onLine = 0;
		}
		this.onLine = onLine;
	}

	/**
	 * 构建上传人类型
	 */
	public Integer getUpLoadType() {
		if (this.sendPersonType != null && !Objects.equals(this.sendPersonId, 0L)) {
			return this.sendPersonType == 0L ? AccountTypeEnum.ASSISTANT.getValue() : this.sendPersonType;
		}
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
        if (!Objects.equals(this.sendPersonId, 0L)) {
            return this.getSendPersonId();
        }
		if (Objects.nonNull(this.ucAssistantId) && !Objects.equals(this.ucAssistantId, 0L)) {
            return this.getUcAssistantId();
        } else if (Objects.nonNull(this.businessId) && !Objects.equals(this.businessId, 0L)) {
            return this.getBusinessId();
        }
        return this.getUcDoctorId();
    }

	/**
	 * 填充默认值
	 */
	public SurveySend fillSurveySendNewField(Survey survey, String sendPerson) {
		this.setSurveyName(survey.getName());
		this.setSurveyType(survey.getType());
		this.setSendMethod(survey.getSendMethod());
		this.setSendPerson(sendPerson);
		if (this.getBusinessId() == null) {
			this.setBusinessId(0L);
		}
		if (this.getActivityFlag() == null) {
			this.setActivityFlag(0);
		}
		if (this.getAdPlanId() == null) {
			this.setAdPlanId(0L);
		}
		if (this.getRecomId() == null) {
			this.setRecomId(0L);
		}
		if (this.getOnLine() == null) {
			this.setOnLine(0);
		}
		this.setSurveyScore(0);
		this.setCreatedAt(new Date());
		this.setSurveyShape(0);
		return this;
	}

	/**
	 * 填充默认值
	 */
	public SurveySend fillSurveySendNewField(Survey survey) {
		this.setSurveyName(survey.getName());
		this.setSurveyType(survey.getType());
		this.setSendMethod(survey.getSendMethod());
		this.setSendPerson(sendPerson);
		this.setCreatedAt(new Date());
		return this;
	}
}
