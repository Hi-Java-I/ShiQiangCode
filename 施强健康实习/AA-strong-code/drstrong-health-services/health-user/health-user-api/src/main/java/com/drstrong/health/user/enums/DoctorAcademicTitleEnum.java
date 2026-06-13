package com.drstrong.health.user.enums;

import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
@AllArgsConstructor
public enum DoctorAcademicTitleEnum {
    //职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师
    DR_PHYSICIAN(0,1, "医师"),
    DR_ASSOCIATE_CHIEF_PHYSICIAN(1, 1,"副主任医师"),
    DR_CHIEF_PHYSICIAN(2, 1,"主任医师"),
    DR_ATTENDING_SURGEON(3, 1,"主治医师"),
    DR_RESIDENT(4, 1,"住院医师"),


    PSYCHOLOGICAL_COUNSELOR(5, 2, "心理咨询师"),
    SECOND_LEVEL_PSYCHOLOGICAL_COUNSELOR(6, 2, "二级心理咨询师"),
    THREE_LEVEL_PSYCHOLOGICAL_COUNSELOR(7, 2, "三级心理咨询师"),

    ONE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(8,  3,"一级健康管理师"),
    SECOND_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(9,  3,"二级健康管理师"),
    THREE_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(10,  3,"三级健康管理师"),
    FOUR_LEVEL_HEALTH_MANAGEMENT_PROFESSIONAL(11,  3,"四级健康管理师"),
    HEALTH_MANAGEMENT_PROFESSIONAL(12,  3,"健康管理师")
    ;

    private final Integer value;

    /**
     * 职业类别(1-医生,2-心理咨询师)
     */
    private final Integer careerType;

    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(DoctorAcademicTitleEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(DoctorAcademicTitleEnum::getDescription).orElse("");
    }

    public static Integer getCareerTypeByValue(Integer value) {
        return Arrays.stream(DoctorAcademicTitleEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(DoctorAcademicTitleEnum::getCareerType).orElse(0);
    }



}
