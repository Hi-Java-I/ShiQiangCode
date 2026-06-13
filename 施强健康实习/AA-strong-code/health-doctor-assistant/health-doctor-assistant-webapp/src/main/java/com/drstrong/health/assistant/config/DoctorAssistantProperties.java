package com.drstrong.health.assistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 医助服务系统配置
 *
 * @Author ：leonis wu
 * @Date ： Created in 16:04 2024/8/20
 * @Description：医助服务系统配置
 * @Modified By：
 */
@Configuration
@ConfigurationProperties(prefix = "doctor.assistant.config")
public class DoctorAssistantProperties {

    /**
     * 分配不处理时间 单位秒 已有配置
     */
    private Long allotRollbackTime;

    /**
     * 分配不处理条数 已有配置
     */


    /**
     * 自动休息开始时间
     */

    /**
     * 自动休息结束时间
     */

    /**
     * 自动休息触发时长
     */

    /**
     * rollbackTime 回滚时长 单位秒
     */

    /**
     * 临回滚时长 单位秒
     */

    /**
     * 全局刷新冷却时间 单位秒
     */

    /**
     * 列表刷新冷却时间 单位秒
     */

}
