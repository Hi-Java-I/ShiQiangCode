package cn.strong.letao.work.order.constants.task;

import cn.strong.letao.work.order.constants.WorkOrderState;

import java.util.Arrays;
import java.util.List;

/**
 * 待办任务常量工具类
 *
 * @author Mars
 * @date 2024/1/24 11:05
 */
public class TodoTaskConstant {
    private TodoTaskConstant() {}

    public static final List<Integer> PENDING_STATES = Arrays.asList(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode(), WorkOrderState.TO_BE_CONFIRM.getCode());
}
