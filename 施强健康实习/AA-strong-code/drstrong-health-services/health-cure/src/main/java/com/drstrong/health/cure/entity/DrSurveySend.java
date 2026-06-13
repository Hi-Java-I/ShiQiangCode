package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 计划/问卷实际推送明细表
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrSurveySend implements Serializable {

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

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    
    private static final long serialVersionUID = 1L;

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
     *  就诊人ID
     */
    private Long patientProfileId;



    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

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
     * 随访量表类型: 0-老问卷，1-新问卷
     */
    private Integer surveyType;

    /**
     * 发送方式: 0手动，1自动
     */
    private Integer sendMethod;

    /**
     * 随访量表回答总分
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

    /**
     * 复诊提醒项目id
     */
    private Long remindItemId;


}
