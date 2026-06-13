package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 排序值
 * @author szz
 * @date 2023/4/25 17:17
 */
@AllArgsConstructor
@Getter
public enum SelectEnum implements BaseCode<Integer, String> {
    CREATE(1,"创建的任务"),
    CHARGE_TASK(2,"负责的任务"),
    BELONG_TASK(3,"执行的任务");

    private final Integer code;

    private final String name;
}
