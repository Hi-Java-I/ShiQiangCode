package cn.strong.letao.work.task.constant;

import cn.strong.letao.work.order.constants.task.TagTypeEnum;

import java.util.Objects;

/**
 * @author 张敏
 * @date 2024-04-12 17:42
 */
public class RedisTagType {

    public static final int EXPIRED_TIME = 60 * 30;

    //待办
    public static final String TASK = "task";

    //日程
    public static final String SCHEDULE = "schedule";

    public static String getTagTypeKey(Long userId, Integer type) {
        String requestKey = RedisKeys.LETAO_UNFINISHED_TASK_CNT + userId;
        if (Objects.equals(type, TagTypeEnum.TODO.getCode())) {
            requestKey = RedisKeys.LETAO_UNFINISHED_TASK_CNT + userId;
        } else if (Objects.equals(type, TagTypeEnum.SCHEDULE.getCode())) {
            requestKey = RedisKeys.LETAO_UNFINISHED_SCHEDULE_CNT + userId;
        }

        return requestKey;
    }

    public static String getTagField(Integer type) {
        if (Objects.equals(type, TagTypeEnum.TODO.getCode())) {
            return TASK;
        } else if (Objects.equals(type, TagTypeEnum.SCHEDULE.getCode())) {
            return SCHEDULE;
        }

        return TASK;
    }
}
