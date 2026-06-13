package com.drstrong.health.third.party.enums;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/3/28 16:05
 * @ClassName: ThirdPartyBacklogEnum
 * @Description : 三方待办操作枚举
 */
@AllArgsConstructor
@Getter
public enum ThirdPartyBacklogEnum {

    /**
     * 操作枚举
     */
    GENERATE(1,"生成代办"),

    COMPLETE(2, "完成待办"),

    INVALID(3, "已失效"),

    ;

    private final Integer value;

    private final String description;

    /**
     * 三方待办和BacklogOperationEnum的转化
     * @param operationValue
     * @return
     */
    public static Integer getConvertBacklogOperation(Integer operationValue) {
        if (ObjectUtil.equals(GENERATE.getValue(), operationValue)) {
            return BacklogOperationEnum.THIRD_PARTY_HEALTH_TASK_GENERATE.getValue();
        } else if (ObjectUtil.equals(COMPLETE.getValue(), operationValue)) {
            return BacklogOperationEnum.THIRD_PARTY_HEALTH_TASK_CLOSE.getValue();
        } else if (ObjectUtil.equals(INVALID.getValue(), operationValue)) {
            return BacklogOperationEnum.THIRD_PARTY_HEALTH_TASK_INVALID.getValue();
        } else {
            return null;
        }
    }
}
