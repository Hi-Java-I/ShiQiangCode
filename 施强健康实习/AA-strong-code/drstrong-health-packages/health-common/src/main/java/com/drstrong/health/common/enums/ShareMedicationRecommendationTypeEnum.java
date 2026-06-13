package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/5/26 14:41
 * @ClassName: ShareMedicationRecommendationTypeEnum
 * @Description : 分享用药建议类型枚举
 */
@Getter
@AllArgsConstructor
public enum ShareMedicationRecommendationTypeEnum {

    /**
     * 分享用药建议类型枚举
     */

    MESSAGE(1, "短信"),

    WEIXIN(2, "微信"),

    QR_CODE(3, "二维码"),

    ;

    private Integer code;

    private String description;

    public static ShareMedicationRecommendationTypeEnum getByCode(Integer code) {
        for (ShareMedicationRecommendationTypeEnum value : ShareMedicationRecommendationTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static String getDescriptionByCode(Integer code) {
        for (ShareMedicationRecommendationTypeEnum value : ShareMedicationRecommendationTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getDescription();
            }
        }
        return null;
    }
}
