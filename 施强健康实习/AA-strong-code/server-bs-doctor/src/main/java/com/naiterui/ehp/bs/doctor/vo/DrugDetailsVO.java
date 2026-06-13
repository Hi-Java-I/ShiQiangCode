/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * @author He Qiang
 * @since 1.0.0
 */
public class DrugDetailsVO {

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 姓名：<code>name</code>
     */
    private String name;

    /**
     * 性别：<code>gender</code>
     */
    private Integer gender;
    /**
     * 年龄：<code>age</code>
     */
    private Integer age;

    private CrmRecomMedicationVO drug;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public CrmRecomMedicationVO getDrug() {
        return drug;
    }

    public void setDrug(CrmRecomMedicationVO drug) {
        this.drug = drug;
    }

}
