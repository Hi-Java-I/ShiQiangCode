package com.naiterui.ehp.bs.cms.modules.app.vo;


import lombok.Data;

@Data
public class HospitalInfoVO {

    /**
     * 医院id
     */
    private Long  hospitalId;

    /**
     * 医院id
     */
    private String  hospitalName;

    /**
     * 医生数量
     */
    private Integer  count;
}
