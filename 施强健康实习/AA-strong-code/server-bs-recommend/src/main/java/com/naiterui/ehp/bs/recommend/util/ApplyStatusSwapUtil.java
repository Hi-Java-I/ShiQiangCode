package com.naiterui.ehp.bs.recommend.util;

import com.drstrong.health.common.enums.MedicationRequireApplySubStatusEnum;

public class ApplyStatusSwapUtil {

    public static Integer convertToSubStatus(Integer mainStatusValue) {
        // 规则映射：主状态值 -> 子状态值
        switch (mainStatusValue) {
            case 0:  return MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue();
            case 1:  return MedicationRequireApplySubStatusEnum.MANUAL_SUCCESS.getValue();
            case 2:  return MedicationRequireApplySubStatusEnum.PAUSE.getValue();
            case 3:  return MedicationRequireApplySubStatusEnum.EXPIRED.getValue();
            case 4:  return MedicationRequireApplySubStatusEnum.BD_OTHER_PRESCRIBE.getValue();
            case 5:  return MedicationRequireApplySubStatusEnum.BD_CANCEL_PRESCRIBE.getValue();
            default: return null;
        }
    }
}
