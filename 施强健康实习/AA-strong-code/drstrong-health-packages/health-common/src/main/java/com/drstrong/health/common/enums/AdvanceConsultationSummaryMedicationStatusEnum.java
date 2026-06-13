package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/4/30 17:42
 * @ClassName: AdvanceConsultationSummaryMedicationStatusEnum
 * @Description : 预问诊小结用药状态枚举
 */
@Getter
@AllArgsConstructor
public enum AdvanceConsultationSummaryMedicationStatusEnum {

    /**
     * 用药状态，0：未服用 1：服用中 2:疗程即将结束 3:疗程已结束
     */
    NOT_TAKEN(0, "未服用"),
    IN_USE(1, "服用中"),
    TREATMENT_IS_ABOUT_TO_END(2, "疗程即将结束"),
    TREATMENT_HAS_ENDED(3, "疗程已结束")
    ;

    private final Integer value;

    private final String description;
}
