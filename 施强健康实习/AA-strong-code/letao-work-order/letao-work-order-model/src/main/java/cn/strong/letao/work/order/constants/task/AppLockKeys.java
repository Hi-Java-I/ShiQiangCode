package cn.strong.letao.work.order.constants.task;

/**
 * 分布式锁KEY管理
 * 
 * @author Mars
 * @date 2022/9/5 15:09
 */
public class AppLockKeys {

    private AppLockKeys() {}

    public static final String APPLICATION_NAME = "letao-task-center";

    public static final String SCHEDULE_REMIND_LOCK = APPLICATION_NAME + ":schedule:remind:lock";

    public static final String DELAY_TASK_LOCK = APPLICATION_NAME + ":delay:task:lock";

    public static final String SCHEDULE_READ_LOCK = APPLICATION_NAME + ":schedule:read:lock";
    public static final String TASK_CONFIG_CREATE_LOCK = APPLICATION_NAME + ":typeConfig:create:lock";

}