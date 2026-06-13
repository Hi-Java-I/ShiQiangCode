package com.drstrong.health.eventcenter.constants;

/**
 * MQ相关常量配置
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/7/28
 */
public class MqFeignConstant {

    /**
     * 时间跨度为 -1 时，默认为关闭状态，不做时间跨度判断
     */
    public static final Integer CLOSE_TIME_SPAN = -1;

    /**
     * 当没有用户中心ID时，默认用户中心传值为 0
     */
    public static final Long DEFAULT_UC_USER_ID = 0L;



}
