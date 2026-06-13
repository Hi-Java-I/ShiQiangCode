package com.naiterui.ehp.bs.emr.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 患者删除自己的线上病历标志
 */
@Getter
@AllArgsConstructor
public enum PatientDeleteEnum {

    /**
     * 不删除：暂时没用，保存的时候未赋值0
     * 筛查未删除的数据使用：{'patientDelete' : null}
     */
    NOT_DELETED(0),
    /**
     * 删除
     */
    DELETED(1);

    private Integer value;

}
