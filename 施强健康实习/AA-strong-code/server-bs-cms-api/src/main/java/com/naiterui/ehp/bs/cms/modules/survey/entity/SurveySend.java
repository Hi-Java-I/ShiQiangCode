package com.naiterui.ehp.bs.cms.modules.survey.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 问卷推送记录
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey_send")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySend extends BaseEntity {
    private static final long serialVersionUID = 1196038712292122119L;
    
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
    
    public static String statusText(Integer status) {
    	if (STATUS_INIT.equals(status)) return "未发送";
    	if (STATUS_SENDED.equals(status)) return "已发送";
    	if (STATUS_ANSWERED.equals(status)) return "已提交";
    	if (STATUS_GUIDED.equals(status)) return "已回复";
    	return "";
    }

    /**
     * 表单类型：随访计划问卷
     */
    public static final int SURVEY_TYPE_PLAN = 1;
    /**
     * 表单类型：直推问卷
     */
    public static final int SURVEY_TYPE_FORM = 2;

    /**
     * 随访量表ID
     */
    private Long surveyId;
    /**
	 * 随访量表名称
	 */
	private String surveyName;
	/**
	 * 随访量表地址
	 */
    private String surveyUrl;
	/**
	 * 随访量表类型：0-老问卷，1-新问卷
	 */
    private Integer surveyType;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    /**
     * 患者ID
     */
    private Long patientId;
    /**
     * 健康管家ID
     */
    private Long businessId;
    
    /**
     * 推送状态0:待推送，1:已推送，2:已提交，3:已指导
     */
    private Integer status;
    /**
     * 发送人姓名
     */
    private String sendPerson;
    /**
     * 发送方式：0手动，1自动
     */
    private Integer sendMethod;
    /**
     * 发送时间
     */
    private Date sendAt;
    
    /**
     * 计划ID
     */
    private Long planId;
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
     * 推荐ID
     */
    private Long recomId;
    /**
     * consult_session ID
     */
    private Long sessionId;
    
    /**
	 * 随访量表回答总分
	 */
	private Integer surveyScore;
	/**
     * 填写开始时间
     */
    private Date writingStart;
    /**
     * 填写时间
     */
    private Date writingAt;
    /**
     * 会话结束时间/订单签收时间，计划执行发送问卷的基准时间
     */
    private Date referenceAt;
    /**
     * 指导建议
     */
    private String guidance;
    /**
     * 指导时间
     */
    private Date guideAt;
    /**
     * 是否临观量表
     */
    private Integer activityFlag;
    /**
     * 医助随访计划Id
     */
    private Long adPlanId;

    /**
     * 处方类型 0线上 1线下
     */
    private Integer onLine;
}
