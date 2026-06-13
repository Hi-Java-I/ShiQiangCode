package com.naiterui.ehp.bs.doctor.bo;

import lombok.Getter;

/**
 * 医生绑定BD关系
 * @author wangjie
 */
@Getter
public class BsUserDoctorBo {
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * BD id
     */
    private Long businessId;
    /**
     * BD用户中心id
     */
    private Long ucUserId;
}
