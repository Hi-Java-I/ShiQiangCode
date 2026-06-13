package com.naiterui.ehp.bs.patient.vo.requestparam;

/**
 * 家庭疾病参数

 * @version 2015年6月26日 上午11:12:54 by Amber
 */
public class FamilyDiseaseParam {
    private Integer member;
    private SelectOrOthersParam disease = new SelectOrOthersParam();

    public Integer getMember() {
        return this.member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public SelectOrOthersParam getDisease() {
        return this.disease;
    }

    public void setDisease(SelectOrOthersParam disease) {
        this.disease = disease;
    }

    public boolean validate() {
        if (this.member == null) {
            return false;
        }
        return true;
    }
}
