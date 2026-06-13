package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 医院对接配置
 * @author wuheng
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum HospitalHisIntegrationEnum {
    /**
     * 门诊病历
     */
    HIS_OFFICE_MEDICAL("case"),
    ;

    private String name;
}
