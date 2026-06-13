package com.naiterui.ehp.bs.emr.enums;


import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @see DataCompleteTypeConstant
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum DataCompleteOperationEnum{
    UNKNOWN(-1,""),
    BASE_INFO_OR_CUSTOM_COMPLETE(1, "基本信息"),
    HISTORY_CUSTOM_COMPLETE(2, "病史信息"),
    LIFE_STYLE_RECORD_COMPLETE(3, "生活方式"),
    OFFLINE_CASE_COMPLETE(4, "线下病历"),
    CHECK_LIAT_COMPLETE(5, "检查表单");

    private Integer code;
    private String name;

    public static DataCompleteOperationEnum val(Integer gender) {
        // values()方法返回enum实例的数组
        if(gender==null){
            return DataCompleteOperationEnum.UNKNOWN;
        }
        return Arrays.stream(values()).filter(s -> gender.equals(s.getCode())).findFirst().orElse(UNKNOWN);
    }
}
