package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;

/**
 * 家庭疾病VO

 * @version 2015年6月26日 上午11:12:54 by Amber
 */
public class FamilyDiseaseVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = 2674559491585101898L;
    private Integer member;
    private SelectOrOthersVO disease = new SelectOrOthersVO();

    public Integer getMember() {
        return this.member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public SelectOrOthersVO getDisease() {
        return this.disease;
    }

    public void setDisease(SelectOrOthersVO disease) {
        this.disease = disease;
    }

}
