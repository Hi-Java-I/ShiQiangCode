package com.naiterui.ehp.bs.recommend.bean.combination;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2024/12/31 10:52
 * @ClassName: CombinationPrescriptionDiagnosisEntity
 * @Description : 组合方关联诊断表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "combination_prescription_diagnosis")
public class CombinationPrescriptionDiagnosisEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 组合方Id
     */
    @TableField(value = "combination_id")
    private Long combinationId;

    /**
     * 诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)
     */
    private Integer diagnosisType;

    /**
     * 诊断ID
     */
    private Long diagnosisId;

    /**
     * 诊断名称
     */
    private String diagnosisName;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;
}
