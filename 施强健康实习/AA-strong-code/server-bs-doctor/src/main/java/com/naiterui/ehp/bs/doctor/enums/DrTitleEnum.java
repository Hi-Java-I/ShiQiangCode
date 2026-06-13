package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @author lsx
 * @projectName bs-doctor
 * @createTime 2022/04/08 15:35
 */
@Getter
@AllArgsConstructor
public enum DrTitleEnum {
    PHYSICIAN(0, 1, "医师"),
    DEPUTY_CHIEF_PHYSICIAN(1, 1, "副主任医师"),
    A_CHIEF_PHYSICIAN(2, 1, "主任医师"),
    ATTENDING_DOCTOR(3, 1, "主治医师"),
    B_CHIEF_PHYSICIAN(4, 1, "主院医师"),

    PSYCHOLOGICAL_COUNSELOR(5, 2, "心理咨询师"),
    SECOND_LEVEL_PSYCHOLOGICAL_COUNSELOR(6, 2, "二级心理咨询师"),
    THREE_LEVEL_PSYCHOLOGICAL_COUNSELOR(7, 2, "三级心理咨询师"),

    ONE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(8, 3, "一级健康管理师"),
    SECOND_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(9, 3, "二级健康管理师"),
    THREE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(10, 3, "三级健康管理师"),
    FOUR_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(11, 3, "四级健康管理师"),
    HEALTH_MANAGEMENT_PROFESSIONAL(12, 3, "健康管理师");

    private final Integer code;

    /**
     * 职业类别(1-医生,2-心理咨询师)
     */
    private final Integer careerType;

    private final String name;

    public static String getDrTitleName(Integer code) {
        DrTitleEnum[] values = DrTitleEnum.values();
        for (DrTitleEnum value : values) {
            if (value.code.equals(code)) {
                return value.getName();
            }
        }
        return null;
    }

    /**
     * 根据职业类型获取职业枚举集合
     * @param careerType
     * @return
     */
    public static List<DrTitleEnum> getByCareerType(Integer careerType) {
        List<DrTitleEnum> drTitleEnums = Lists.newArrayList();
        DrTitleEnum[] values = DrTitleEnum.values();
        for (DrTitleEnum value : values) {
            if (value.careerType.equals(careerType)) {
                if (careerType == 1 && value.code == 0) {
                    continue;
                }
                drTitleEnums.add(value);
            }
        }
        return drTitleEnums;
    }
}
