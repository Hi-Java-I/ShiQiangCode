package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

/**
 * 医生绑定销售的状态
 */
@Getter
public enum BsUserDoctorStatusEnum {

    ENABLE(0,"正常"),
    DISABLE(1,"禁用"),
    DELETE(2,"启用");

    private Integer status;
    private String desc;
    BsUserDoctorStatusEnum(Integer status,String desc){
        this.status=status;
        this.desc=desc;
    }
}
