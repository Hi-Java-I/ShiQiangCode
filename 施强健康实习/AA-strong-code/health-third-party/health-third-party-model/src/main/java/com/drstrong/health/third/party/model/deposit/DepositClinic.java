package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

@Data
public class DepositClinic implements Serializable {
    private static final long serialVersionUID = -2445010644389976296L;
    /** 诊所编号[必填] */
    private String id;
    /** 诊所名称[必填] */
    private String name;
    /** 诊所医保编码 */
    private String ins_id;
    /** 诊所电话 */
    private String phone;

}
