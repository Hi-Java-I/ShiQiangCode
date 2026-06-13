package com.naiterui.ehp.bs.cms.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@Getter
@AllArgsConstructor
public enum AgencyEnum {
    /*互联网医院*/
    UNKNOWN(-1,""),
    DEFAULT(0,""),
    HAI_NAN(1, "海南施强互联网医院"),
    TONG_LU(2, "桐庐施强互联网医院");
    ;
    public final Integer code;

    public final String content;

    public static AgencyEnum val(Integer gender) {
        // values()方法返回enum实例的数组
        if(gender==null){
            return AgencyEnum.UNKNOWN;
        }
        return Arrays.stream(values()).filter(s -> gender.equals(s.getCode())).findFirst().orElse(null);
    }

    public static String getContentByCode(int code) {
        return Arrays.stream(AgencyEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(AgencyEnum::getContent).orElse(CharSequenceUtil.EMPTY);
    }

    public static AgencyEnum getByContent(String content) {
        if (CharSequenceUtil.isEmpty(content)) {
            return null;
        }
        // 只匹配 code 为 1 或 2 的枚举
        return Arrays.stream(AgencyEnum.values())
                .filter(x -> (x.getCode() == 1 || x.getCode() == 2) && Objects.equals(content, x.getContent()))
                .findFirst()
                .orElse(null);
    }


}
