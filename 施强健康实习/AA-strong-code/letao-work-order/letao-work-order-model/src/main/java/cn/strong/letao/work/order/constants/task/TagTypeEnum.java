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
public enum TagTypeEnum  implements BaseCode<Integer, String> {
    TODO(1,"待办"),
    SCHEDULE(2,"日程");

    private final Integer code;

    private final String name;
}
