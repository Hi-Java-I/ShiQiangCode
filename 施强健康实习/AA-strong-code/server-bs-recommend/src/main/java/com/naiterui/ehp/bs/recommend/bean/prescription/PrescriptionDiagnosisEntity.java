package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 处方关联诊断表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_diagnosis", autoResultMap = true)
public class PrescriptionDiagnosisEntity implements Serializable {


    private static final long serialVersionUID = 906233536303318209L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方编号
     */
    private String prescriptionSn;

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
     * 诊断编码
     */
    private String diagnosisCode;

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
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

}
