package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bs.recommend.bean.AdvanceMedicalRecord;

/**
 * 自动审核预病历
 * <p/> 用于特定场景下，系统自动审核预病历，无需医生人工审核
 *
 * @author liuqiuyi
 * @date 2025/11/18 19:31
 */
public interface AutoAdvanceMedicalRecord {

    /**
     * 判断是否要自动审核预病历
     *
     * @param advanceMedicalRecord 预病历
     * @return 是否要自动审核
     * @author liuqiuyi
     * @date 2025/11/18 20:27
     */
    boolean isAutoAdvanceMedicalRecord(AdvanceMedicalRecord advanceMedicalRecord);
}
