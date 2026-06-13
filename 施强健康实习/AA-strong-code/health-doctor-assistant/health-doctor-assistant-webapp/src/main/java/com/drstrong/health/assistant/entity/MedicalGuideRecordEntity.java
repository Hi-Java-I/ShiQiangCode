package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description MedicalGuideRecordEntity
 * @since 2024/11/26
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("medical_guide_record")
public class MedicalGuideRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long ucPatientId;

    private Long ucDoctorId;

    private String groupId;

    /**
     * GuideCooperationTypeEnum
     */
    private Integer cooperationType;

    /**
     * GuideWorkOrderTriggerTypeEnum
     */
    private Integer triggerType;

    /**
     * GuideUserSourceTypeEnum
     */
    private Integer userSource;

    private Long workOrderId;

    private String aiConversationId;

    private String summaryId;

    private Integer informFlag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    private Long changedBy;

    @TableLogic
    private Integer delFlag;
}
