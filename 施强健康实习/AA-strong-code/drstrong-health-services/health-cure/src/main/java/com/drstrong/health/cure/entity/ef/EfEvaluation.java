package com.drstrong.health.cure.entity.ef;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 评价
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("ef_evaluation")
@Builder
public class EfEvaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 业务id
     */
    private Long businessId;

    /**
     * 业务类型：1问诊 2医助服务
     */
    private Integer businessType;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生用户中心id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private String doctorName;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;


    /**
     * 患者用户中心id
     */
    private Long patientId;

    /**
     * bd用户中心id
     */
    private Long bdUcId;

    /**
     * 患者用户中心id
     */
    private String patientName;
    /**
     * 评价状态：0待评价，1已评价
     */
    private Integer evaluateStatus;

    /**
     * 审核状态：0待审核，1审核通过，2审核不通过
     */
    private Integer auditStatus;

    /**
     * 审核时间
     * */
    private Date auditTime;

    /**
     * 审核id
     * */
    private Long auditId;

    /**
     * 是否精选 0 默认 1 精选
     */
    private Integer chosenStatus;

    /**
     * 精选人id
     */
    private Long chosenId;

    /**
     * 精选时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date chosenTime;

    /**
     * 评价人类型 1 系统评价 2 患者  3 医助
     * */
    private Integer evaluatorType;

    /**
     * 评价人id
     * */
    private Long evaluatorId;

    /**
     * 互联网医院id
     */
    private Integer agencyId;

    /**
     * 评价分值，5分制
     */
    private BigDecimal score;

    /**
     * 评价内容
     */
    private String content;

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
     * 评价时间
     * */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date evaluateTime;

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
    @TableLogic
    private Integer deleteFlag;


}
