package cn.strong.letao.work.task.constant;

import lombok.Data;

/**
 * 待办显示信息
 * @author szz
 * @date 2023/6/19 16:12
 */
@Data
public class ToDoContentConstant {
    private ToDoContentConstant() {}

    public static final String TO_DO_PENDING = "您有一条来自“%s”的“%s”任务，需要处理";
    public static final String TO_DO_FINISHED = "您的一条来自“%s”的“%s”任务已完成";
    public static final String TO_DO_OVERTIME = "您的“%s”任务已超时，请及时处理";
    public static final String TO_DO_INVALID = "您的“%s”任务已失效";
}
