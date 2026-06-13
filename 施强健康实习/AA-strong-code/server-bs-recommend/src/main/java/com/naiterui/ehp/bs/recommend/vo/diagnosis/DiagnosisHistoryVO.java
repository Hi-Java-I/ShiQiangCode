/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 诊断历史记录 VO
 * @author xushaohua
 * @since 2.1.1
 */
@Data
public class DiagnosisHistoryVO implements Serializable {

    /**
     * 历史诊断表的主键id
     */
    private Long historyDiagnosisId;

    /**
     * 诊断id
     */
    private Long diagnosisId;

    /**
     * 诊断名称
     */
    private String diagnosisName;

    /**
     * 诊断备注
     */
    private String diagnosisRemark;


    /**
     * 诊断类型 1-西药 2-中药
     */
    private Integer diagnosisType;
}
