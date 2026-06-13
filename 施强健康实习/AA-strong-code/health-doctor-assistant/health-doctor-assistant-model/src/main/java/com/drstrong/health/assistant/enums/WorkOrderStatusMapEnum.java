package com.drstrong.health.assistant.enums;

import com.drstrong.health.assistant.model.response.WorkOrderCardMapVO;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zws
 * 工单状态映射枚举
 */

@AllArgsConstructor
@Getter
public enum WorkOrderStatusMapEnum {

    PENDING_STR(100, "待处理", HealthArchivesActionTypeEnum.TO_DEAL),
    DOING_STR(101, "处理中", HealthArchivesActionTypeEnum.IN_DEAL),
    FINISHED_STR(200, "已完成", HealthArchivesActionTypeEnum.FINISH),
    INVALID_STR(400, "已失效", HealthArchivesActionTypeEnum.LOST_EFFECTIVENESS),
    PASS_STR(406, "已过期", HealthArchivesActionTypeEnum.EXPIRE);

    private final Integer code;
    private final String name;
    private final HealthArchivesActionTypeEnum relation;

    public static WorkOrderStatusMapEnum getByCode(WorkOrderCardMapVO workOrderCardMapVO) {
        return Arrays.stream(values()).filter(x -> x.getCode().equals(workOrderCardMapVO.getWorkOrderStatus()))
                .findFirst().orElse(null);
    }
}
