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
public enum HospitalHisDiseaseTypeEnum {
    /**
     * 金华医院病历
     */
    JH_HIS_OFFICE_MEDICAL(13),
    ;

    private Integer type;
}
