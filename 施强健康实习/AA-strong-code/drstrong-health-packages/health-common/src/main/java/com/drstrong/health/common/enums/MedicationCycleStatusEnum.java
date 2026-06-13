package com.drstrong.health.common.enums;

import lombok.Data;
import lombok.Getter;


/**
 * 签收状态
 * @author admin
 */
@Getter
public enum MedicationCycleStatusEnum {

    NOT_EFFECTIVE(0, "未生效"),
    EFFECTIVE(1, "生效"),
   ;

    private Integer code;
    private String msg;

    MedicationCycleStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
