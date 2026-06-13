package cn.strong.letao.work.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户可以查看的部门ID个性化配置
 * 
 * @author Mars
 * @date 2022/11/7 16:11
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "letao.work-order")
public class UserDeptListConfig {

    /**
     * 可以查询所有部门工单的用户ID列表
     */
    private List<Long> allDeptUserIds;

    /**
     * 需查询部门维度的用户ID列表
     */
    private List<Long> deptUserIds;

    /**
     * 用户ID可以查看的部门ID列表
     */
    private Map<Long, Set<Long>> userIdAndDeptIdsMap;
}
