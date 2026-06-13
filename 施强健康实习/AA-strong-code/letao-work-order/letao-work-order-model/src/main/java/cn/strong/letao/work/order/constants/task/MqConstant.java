package cn.strong.letao.work.order.constants.task;

/**
 * MQ常量类
 * 
 * @author Mars
 * @date 2023/6/21 9:46
 */
public class MqConstant {

    private MqConstant() {}

    /**
     * 日程提醒TOPIC
     */
    public static final String SCHEDULE_REMIND_TOPIC = "schedule_remind_topic";

    /**
     * 日程提醒GROUP
     */
    public static final String SCHEDULE_REMIND_GROUP = "schedule_remind_group";

    /**
     * 延时任务TOPIC
     */
    public static final String DELAY_TASK_TOPIC = "delay_task_topic";

    /**
     * 延时任务GROUP
     */
    public static final String DELAY_TASK_GROUP = "delay_task_group";

}
