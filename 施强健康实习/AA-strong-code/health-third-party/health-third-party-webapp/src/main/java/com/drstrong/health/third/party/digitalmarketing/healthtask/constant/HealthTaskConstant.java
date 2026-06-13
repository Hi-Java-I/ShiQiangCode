package com.drstrong.health.third.party.digitalmarketing.healthtask.constant;

import java.text.SimpleDateFormat;

/**
 * @Author Zan
 * @Create 2025/4/1 16:14
 * @ClassName: HealthTaskConstant
 * @Description : 健康提供三方常量值
 */
public class HealthTaskConstant {

    public static final Integer BACKLOG_CONTENT_MAX_LENGTH = 500;

    public static final Integer BACKLOG_TITLE_MAX_LENGTH = 50;

    public static final Integer BACKLOG_SUB_TITLE_MAX_LENGTH = 50;

    public static final String DEFAULT_BACKLOG_TITLE = "待办";

    /**
     * 生成待办操作 1
     */
    public static final Integer DEFAULT_OPERATION = 1;

    public static final SimpleDateFormat EXPIRED_TIME_FORMATTER = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

}
