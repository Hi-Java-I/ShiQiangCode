package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务类型枚举
 * @author szz
 * @date 2023/6/13 10:39
 */
@AllArgsConstructor
@Getter
public enum OpModeEnum implements BaseCode<Integer, String> {
    SELF(0,"仅自己"),
    SELF_AND_FUTURE(1, "自己及将来"),
    ALL(2,"所有");

    private final Integer code;

    private final String name;
}
