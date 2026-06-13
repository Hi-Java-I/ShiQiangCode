package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务关联类型枚举
 *
 * @author Mars
 * @date 2023/9/17 16:53
 */
@AllArgsConstructor
@Getter
public enum TaskRelationTypeEnum implements BaseCode<Integer, String> {
    PERSON_SCHEDULE_GROUP(11, "个人日程分组"),
    SCHEDULE_REPEAT_EVENT(12, "日程重复事件"),
    ;

    private final Integer code;

    private final String name;
}
