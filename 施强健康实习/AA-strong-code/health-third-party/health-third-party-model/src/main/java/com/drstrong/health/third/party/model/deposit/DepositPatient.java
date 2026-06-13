package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositPatient implements Serializable {
    private static final long serialVersionUID = 9128203193730483119L;
    /** 病人编号[必填] */
    private String id;
    /** 病人姓名[必填] */
    private String patient_name;
    /** 身份证号 */
    private String id_card;
    /** 病人电话[必填] */
    private String patient_phone;
    /** 收货人姓名[必填] */
    private String express_name;
    /** 收货人电话[必填] */
    private String express_phone;
    /** 地址[必填] */
    private String express_address;
    /** 性别  0：女 1：男  2：未知 */
    private String sex;
    /** 年龄 */
    private String age;

}
