package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 复诊提醒
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Accessors(chain = true)
public class CureReConsultRemind implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 模板标志：0非模板，1模板
     */
    private Integer templateFlag;

    /**
     * 如果是非模板，该字段标志数据来源，就是当前表主键
     */
    private Long templateId;

    /**
     * 处方id
     */
    private Long recomId;


    /**
     *  就诊人ID
     */
    private Long patientProfileId;



    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 多少天后提醒
     */
    private Integer remindDays;

    /**
     * 复诊提醒内容
     */
    private String remindContent;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 复诊提醒状态：0初始状态，1已生成定时任务，2已发送
     */
    private Integer remindStatus;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    
    private Long createdBy;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 删除标记  1表示已删除
     */
    @TableLogic
    private Integer deleteFlag;
    
}
