package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 预问诊小结
 * @author Zan421
 * @TableName advance_consultation_summary
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value ="advance_consultation_summary", autoResultMap = true)
public class AdvanceConsultationSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 预病历ID
     */
    @TableField(value = "advance_medical_record_id")
    private Long advanceMedicalRecordId;

    /**
     * 用药状态 0：未服用 1：服用中 2:疗程即将结束 3:疗程已结束
     */
    @TableField(value = "medication_status")
    private Integer medicationStatus;

    /**
     * 用药清单
     */
    @TableField(value = "medication_situation", typeHandler = JacksonTypeHandler.class)
    private List<String> medicationSituation;

    /**
     * 用药补充说明
     */
    @TableField(value = "medication_supplement_describe")
    private String medicationSupplementDescribe;

    /**
     * 版本号
     */
    @TableField(value = "version")
    private Integer version;

    /**
     * 创建人
     */
    @TableField(value = "created_by")
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 修改人
     */
    @TableField(value = "changed_by")
    private Long changedBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at")
    private Date changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableField(value = "del_flag")
    @TableLogic
    private Integer delFlag;
}