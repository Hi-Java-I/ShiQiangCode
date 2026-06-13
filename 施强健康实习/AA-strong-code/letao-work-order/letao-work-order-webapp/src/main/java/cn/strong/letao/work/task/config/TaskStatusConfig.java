package cn.strong.letao.work.task.config;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/**
 * 任务状态相关配置
 * 
 * @author Mars
 * @date 2023/4/10 14:01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "letao.task")
public class TaskStatusConfig {

    /**
     * 配置某个系统来源对应的不同任务处理事件的前置约束状态
     */
    private Map<Long, Map<TaskEventEnum, List<Integer>>> systemSourceAndTaskPreStatusMap;

    /**
     * 配置某个系统来源创建任务时的初始状态
     */
    private Map<Long, Integer> systemSourceAndInitStatusMap;
}


