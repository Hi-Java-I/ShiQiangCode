package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 随访量表实际推送表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey_send")
@TableName(value = "dr_survey_send")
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

	@ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
	@Column(name = "survey_source")
	private Integer surveySource;
}
