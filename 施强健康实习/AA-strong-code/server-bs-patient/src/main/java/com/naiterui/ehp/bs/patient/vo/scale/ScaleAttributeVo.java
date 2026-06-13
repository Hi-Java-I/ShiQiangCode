package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;

/**量表属性

 * @Date:2018/12/4
 * @Time:15:40
 * @Version:V1.0
 */
public class ScaleAttributeVo implements Serializable {

    private static final long serialVersionUID = -1288740564265879512L;

    private String formId;
    private String sceneId;
    private String extBizId;
    private String formName;
    private Long patientId;
    private Long doctorId;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }

    public String getExtBizId() {
        return extBizId;
    }

    public void setExtBizId(String extBizId) {
        this.extBizId = extBizId;
    }


}
