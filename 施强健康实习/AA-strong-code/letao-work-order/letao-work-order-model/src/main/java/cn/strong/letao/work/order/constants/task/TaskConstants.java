package cn.strong.letao.work.order.constants.task;

import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/7 18:09
 */
public class TaskConstants {

    private TaskConstants() {}

    public static final LocalDateTime MIN_LOCAL_DATE_TIME = LocalDateTime.of(1970, 1, 1, 0, 0, 0);

    public static final LocalDateTime MAX_LOCAL_DATE_TIME = LocalDateTime.of(2099, 12, 31, 23, 59, 59);

    public static final String REMARK = "remark";

    public static final String DEFAULT_PARENT_PATH = "0-";

    public static final String TASK_ID = "taskId";


    public static final Integer EIGHT_INTEGER = 8;

    public static final Integer THIRD_INTEGER = 3;

    public static final String PERSON_SCHEDULE_GROUP = "PERSON_SCHEDULE_GROUP";
    public static final String PERSON_SCHEDULE_GROUP_PREFIX = "g";

}
