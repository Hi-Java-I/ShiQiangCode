package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 身份证到期枚举
 *
 * @author zws
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum IdentityCardExpireStatusEnum {

    /**
     * 30天到期
     */
    EXPIRE_30(30, "30天"),
    /**
     * 60天到期
     */
    EXPIRE_60(60, "60天"),
    /**
     * 90天到期
     */
    EXPIRE_90(90, "90天"),
    ;
    private final Integer value;
    private final String description;

    IdentityCardExpireStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static List<IdentityCardExpireStatusEnum> getAllIdentityCardExpireStatusEnum() {
        return Arrays.asList(IdentityCardExpireStatusEnum.values());
    }

    public static String getDesByCode(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(IdentityCardExpireStatusEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }
}
