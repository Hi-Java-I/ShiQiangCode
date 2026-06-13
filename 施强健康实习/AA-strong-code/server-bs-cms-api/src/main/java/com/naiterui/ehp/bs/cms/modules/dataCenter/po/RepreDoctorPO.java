package com.naiterui.ehp.bs.cms.modules.dataCenter.po;


import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/28
 * @Description:
 */
@Data
public class RepreDoctorPO implements Serializable{
    private static final long serialVersionUID = 1903541109317505892L;

    private Long departmentId;
    private String departmentName;
    private String erpId;
    private Long repreId;
    private String repreName;
    private Long unitId;
    private String unitName;
    private Long doctorId;
    private String doctorName;
    private Long cityId;
    private String cityName;
}