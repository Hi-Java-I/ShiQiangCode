package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @Author zth
 * @Date 2025/03/03/9:45
 */
@Getter
public enum WorkOrderStateEnum {
    NOT_PROCESSED("未确认,工单未处理", Arrays.asList(1, 100)),
    PROCESSING("未确认,工单处理中", Collections.singletonList(101));

    private final String status;
    private final List<Integer> stateValues;

    WorkOrderStateEnum(String status, List<Integer> stateValues) {
        this.status = status;
        this.stateValues = stateValues;
    }

    public String getStatus() {
        return status;
    }

    public boolean contains(int state) {
        return stateValues.contains(state);
    }
}
