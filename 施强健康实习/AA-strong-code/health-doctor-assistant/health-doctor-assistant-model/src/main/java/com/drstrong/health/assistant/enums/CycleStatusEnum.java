package com.drstrong.health.assistant.enums;

import com.drstrong.health.common.exception.BusinessException;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/11/13 11:05
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@ApiModel("全病程周期枚举")
public enum CycleStatusEnum {
    /**
     *
     */
    IN_PROGRESS(0, "进行中"),

    COMPLETED(1, "已结束");

    private Integer code;
    private String value;

    /**
     * 根据代码获取枚举值
     *
     * @param code 枚举代码
     * @return 枚举值
     */
    public static CycleStatusEnum fromCode(Integer code) {
        for (CycleStatusEnum status : CycleStatusEnum.values()) {
            if (Objects.equals(status.getCode(), code)) {
                return status;
            }
        }
        throw new BusinessException("全病程周期枚举,未找到对应的枚举值" + code);
    }
}