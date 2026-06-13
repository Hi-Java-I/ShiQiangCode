package cn.strong.letao.work.task.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/**
 * 任务类型配置
 * 
 * @author Mars
 * @date 2023/4/10 14:01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "letao.type-config")
public class TaskTypeConfigProperties {

    private Map<Integer, List<String>> tagTypeAppIdsMap;

}


