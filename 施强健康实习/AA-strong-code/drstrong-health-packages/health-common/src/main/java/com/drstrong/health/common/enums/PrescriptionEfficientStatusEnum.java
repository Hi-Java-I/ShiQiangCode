package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.http.auth.AUTH;

import java.util.Arrays;
import java.util.Objects;

/**
 * 处方有效状态
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2023/12/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum PrescriptionEfficientStatusEnum {

    INVALID(0, "无效"),
    EFFECTIVE(1, "有效"),
    ;

    private Integer value;

    private String desc;

    public static String getDescByValue(Integer value) {
        return Arrays.stream(PrescriptionEfficientStatusEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(PrescriptionEfficientStatusEnum::getDesc).orElse(CharSequenceUtil.EMPTY);
    }
}
