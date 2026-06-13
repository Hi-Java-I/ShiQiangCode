/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.param;

import java.io.Serializable;
import java.util.List;

/**
 * 临床诊断

 * @since 2.14
 */
public class DiagnosisParamVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7678215882159504556L;
    private Long doctorId;
    private List<String> diagnosis;

    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

}
