package com.drstrong.health.assistant.cycle.enums;

import com.drstrong.health.common.exception.BusinessException;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * 全病程周期的枚举
 *
 * @author liuqiuyi
 * @date 2024/11/13 09:32
 */
@ApiModel("全病程周期的枚举")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum DiseaseCourseCycleBusinessTypeEnum {
    /**
     *
     */
    SCAN_CODE(1, "scan_code", "扫码"),
    ADD_PRESCRIPTION(2, "add_prescription", "开处方"),
    ADD_MEDICAL_RECORDS(3, "add_medical_records", "补充诊疗记录"),
    START_NEW_CYCLE(4, "start_new_cycle", "开始新周期"),
    START_NEW_CYCLE_STOP_OLD(5, "start_new_cycle_stop_old", "开始新周期并且失效老周期"),
    NO_NEED_RESERVE(6, "no_need_reserve", "预约单无需复诊"),
    VERIFICATION_RESERVE(7, "verification_reserve", "核销预约单"),
    ;

    /**
     * 数据库 code
     */
    private Integer code;

    private String businessCode;

    private String value;

    public static DiseaseCourseCycleBusinessTypeEnum fromCode(Integer code) {
        for (DiseaseCourseCycleBusinessTypeEnum status : DiseaseCourseCycleBusinessTypeEnum.values()) {
            if (Objects.equals(status.getCode(), code)) {
                return status;
            }
        }
        throw new BusinessException("全病程周期枚举,未找到对应的枚举值" + code);
    }
}
