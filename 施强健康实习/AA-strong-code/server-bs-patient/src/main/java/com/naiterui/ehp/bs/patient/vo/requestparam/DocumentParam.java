package com.naiterui.ehp.bs.patient.vo.requestparam;

import java.util.List;

/**
 * 患者档案信息参数，用于接口接收前端编辑信息。

 * @version 2015年6月25日 下午11:45:23 by Amber
 */
public class DocumentParam {
    /**
     * <婚姻状态，0：未婚；1：已婚>
     */
    private Short maritalStatus;
    /**
     * <身高>
     */
    private Integer height;
    /**
     * <体重>
     */
    private Integer weight;
    /**
     * <过敏药物>
     */
    private SelectOrOthersParam medicAllergys;
    /**
     * <过往病史>
     */
    private SelectOrOthersParam pastDiseases;
    /**
     * <家族病史。数组size=0标识无家族病>
     */
    private List<FamilyDiseaseParam> familyDiseases;
    /**
     * <遗传病>
     */
    private SelectOrOthersParam hereditaryDiseases;
    /**
     * <吸烟情况>
     */
    private SmokeParam smokeParam;
    /**
     * <饮酒情况>
     */
    private DrinkParam drinkParam;

    public Short getMaritalStatus() {
        return this.maritalStatus;
    }

    public void setMaritalStatus(Short maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public Integer getHeight() {
        return this.height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getWeight() {
        return this.weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public SelectOrOthersParam getMedicAllergys() {
        return this.medicAllergys;
    }

    public void setMedicAllergys(SelectOrOthersParam medicAllergys) {
        this.medicAllergys = medicAllergys;
    }

    public SelectOrOthersParam getPastDiseases() {
        return this.pastDiseases;
    }

    public void setPastDiseases(SelectOrOthersParam pastDiseases) {
        this.pastDiseases = pastDiseases;
    }

    public List<FamilyDiseaseParam> getFamilyDiseases() {
        return this.familyDiseases;
    }

    public void setFamilyDiseases(List<FamilyDiseaseParam> familyDiseases) {
        this.familyDiseases = familyDiseases;
    }

    public SmokeParam getSmoke() {
        return this.smokeParam;
    }

    public void setSmoke(SmokeParam smokeParam) {
        this.smokeParam = smokeParam;
    }

    public DrinkParam getDrink() {
        return this.drinkParam;
    }

    public void setDrink(DrinkParam drinkParam) {
        this.drinkParam = drinkParam;
    }

    public SelectOrOthersParam getHereditaryDiseases() {
        return this.hereditaryDiseases;
    }

    public void setHereditaryDiseases(SelectOrOthersParam hereditaryDiseases) {
        this.hereditaryDiseases = hereditaryDiseases;
    }
}
