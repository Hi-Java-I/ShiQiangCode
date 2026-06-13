package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 计划任务状态枚举
 *
 * @author Mars
 * @date 2023/9/17 16:53
 */
@AllArgsConstructor
@Getter
public enum ScheduleTaskSourceTypeEnum implements BaseCode<Integer, String> {
    SCHEDULE_REMIND(1, "日程提醒"),
    DELAY_TASK(2, "延时任务"),
    ;

    private final Integer code;

    private final String name;
}
