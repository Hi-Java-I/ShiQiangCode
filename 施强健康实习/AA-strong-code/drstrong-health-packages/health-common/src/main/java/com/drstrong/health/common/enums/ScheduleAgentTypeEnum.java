package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 审核类型
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ScheduleAgentTypeEnum {
    AGENT(1, "代办"),
    SCHEDULE(2, "日程"),
    ;

    private Integer code;

    private String value;

    public static String getValueByCode(Integer code) {
        return Arrays.stream(ScheduleAgentTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(ScheduleAgentTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static Boolean isSchedule(Integer code) {
        return SCHEDULE.code.equals(code);
    }

    public static Boolean isAgent(Integer record) {
        return AGENT.code.equals(record);
    }
}
