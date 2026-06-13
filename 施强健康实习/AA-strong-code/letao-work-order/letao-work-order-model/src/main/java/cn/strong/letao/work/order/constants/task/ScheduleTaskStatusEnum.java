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
public enum ScheduleTaskStatusEnum implements BaseCode<Integer, String> {
    PENDING(1, "待处理"),
    DOING(2, "处理中"),
    SUCCESS(3, "处理成功"),
    FAIL(4, "处理失败"),
    EXCEPTION(5, "处理异常"),
    CALL_BACK_EXCEPTION(6, "回调异常"),

    ;

    private final Integer code;

    private final String name;
}
