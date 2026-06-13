package cn.strong.letao.work.task.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;
import java.util.Set;

/**
 * 乐课日程配置
 *
 * @author Mars
 * @date 2025/7/31 14:28
 */
@Data
@ConfigurationProperties(prefix = "leke.schedule")
public class LekeScheduleConfigProperties {

    private Set<String> appIds;

    private Map<String, Integer> appIdAndTypeMap;

    private String lekeSchoolClassAppId;

}


