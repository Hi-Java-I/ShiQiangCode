package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import lombok.Data;

/**
 * @author liping
 * @since 2023/5/30
 */
@Data
public class ActivityDiagnosisVO {

    /**
     * 诊断id
     */
    private Long diagnosisId;

    /**
     * 诊断类型：1-西医诊断，2-中医诊断
     */
    private Integer diagnosisType;

    /**
     * 诊断名称
     */
    private String diagnosisName;

}
