package com.drstrong.health.user.config.properties;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 15:30
 * @ClassName: ScaleCenterProperties
 * @Description : 量表中心相关配置
 */
@Data
@Configuration
public class ScaleCenterProperties {

    /**
     * 简单的测试量表ID
     */
    @Value("${user.simple-test.scale.id:102}")
    private Long userSimpleTestScaleId;

    /**
     * 简单的测试量表封面图
     */
    @Value("${user.simple-test.scale-cover-img:https://file.drstrong.cn/frontend/activity/share.png}")
    private String userSimpleTestScaleCoverImg;

    /**
     * 【医生端】量表项目标签可见白名单配置
     */
    @ApolloJsonValue("${user.scale.project.label.white.list:[1,2,3]}")
    private List<Long> scaleProjectLabelWhiteList;

    /**
     * 定时任务——更新量表使用人数范围区间最小值
     */
    @Value("${user.scale.usage.count.increment.min:1}")
    private Integer scaleUsageCountIncrementMin;

    /**
     * 定时任务——更新量表使用人数范围区间最大值
     */
    @Value("${user.scale.usage.count.increment.max:6}")
    private Integer scaleUsageCountIncrementMax;
}
