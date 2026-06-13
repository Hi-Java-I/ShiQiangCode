package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 健管-医患关联表
 * </p>
 *
 * @author liping
 * @since 2023-11-10
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("da_doctor_patient_relation")
public class DaDoctorPatientRelationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 健管乐桃ID
     */
    private Long doctorAssistantLetaoUserId;

    /**
     * 医生助手用户中心id
     */
    private Long doctorAssistantUcUserId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 删除标记：0-正常未删除，1-已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private String changedBy;


}
