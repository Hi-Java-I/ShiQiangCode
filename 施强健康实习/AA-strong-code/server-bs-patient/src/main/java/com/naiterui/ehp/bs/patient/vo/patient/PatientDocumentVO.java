package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;
import java.util.List;

/**
 * 患者档案vo

 * @version 2015年6月28日 下午6:04:46 by Amber
 */
public class PatientDocumentVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = 5816015059922189921L;
    private String height;
    private String weight;
    private String maritalStatus;
    private SelectOrOthersVO medicAllergys;
    private SelectOrOthersVO pastDiseases;
    private List<FamilyDiseaseVO> familyDiseases;
    private SelectOrOthersVO hereditaryDiseases;
    private SmokeVO smoke;
    private DrinkVO drink;

    public String getHeight() {
        return this.height == null ? "" : this.height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWeight() {
        return this.weight == null ? "" : this.weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getMaritalStatus() {
        return this.maritalStatus == null ? "0" : this.maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public SelectOrOthersVO getMedicAllergys() {
        return this.medicAllergys;
    }

    public void setMedicAllergys(SelectOrOthersVO medicAllergys) {
        this.medicAllergys = medicAllergys;
    }

    public SelectOrOthersVO getPastDiseases() {
        return this.pastDiseases;
    }

    public void setPastDiseases(SelectOrOthersVO pastDiseases) {
        this.pastDiseases = pastDiseases;
    }

    public List<FamilyDiseaseVO> getFamilyDiseases() {
        return this.familyDiseases;
    }

    public void setFamilyDiseases(List<FamilyDiseaseVO> familyDiseases) {
        this.familyDiseases = familyDiseases;
    }

    public SelectOrOthersVO getHereditaryDiseases() {
        return this.hereditaryDiseases;
    }

    public void setHereditaryDiseases(SelectOrOthersVO hereditaryDiseases) {
        this.hereditaryDiseases = hereditaryDiseases;
    }

    public SmokeVO getSmoke() {
        return this.smoke;
    }

    public void setSmoke(SmokeVO smoke) {
        this.smoke = smoke;
    }

    public DrinkVO getDrink() {
        return this.drink;
    }

    public void setDrink(DrinkVO drink) {
        this.drink = drink;
    }

}
