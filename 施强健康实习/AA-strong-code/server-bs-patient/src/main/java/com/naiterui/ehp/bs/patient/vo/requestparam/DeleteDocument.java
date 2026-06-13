package com.naiterui.ehp.bs.patient.vo.requestparam;

/**
 * 关闭档案参数

 * @version 2015年7月1日 上午1:46:57 by Amber
 */
public class DeleteDocument {
    private Integer medicationAllergy;
    private Integer pastDisease;
    private Integer familyDiseases;
    private Integer hereditaryDisease;
    private Integer smoke;
    private Integer drink;

    public Integer getMedicationAllergy() {
        return this.medicationAllergy;
    }

    public void setMedicationAllergy(Integer medicationAllergy) {
        this.medicationAllergy = medicationAllergy;
    }

    public Integer getPastDisease() {
        return this.pastDisease;
    }

    public void setPastDisease(Integer pastDisease) {
        this.pastDisease = pastDisease;
    }

    public Integer getFamilyDiseases() {
        return this.familyDiseases;
    }

    public void setFamilyDiseases(Integer familyDiseases) {
        this.familyDiseases = familyDiseases;
    }

    public Integer getHereditaryDisease() {
        return this.hereditaryDisease;
    }

    public void setHereditaryDisease(Integer hereditaryDisease) {
        this.hereditaryDisease = hereditaryDisease;
    }

    public Integer getSmoke() {
        return this.smoke;
    }

    public void setSmoke(Integer smoke) {
        this.smoke = smoke;
    }

    public Integer getDrink() {
        return this.drink;
    }

    public void setDrink(Integer drink) {
        this.drink = drink;
    }

}
