package com.drstrong.health.user.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/8/27 9:46
 * @ClassName: ApolloConfig
 * @Description : Apollo相关基础配置
 */
@Getter
@Configuration
public class ApolloConfig {

    @Value("#{'${user.apollo.patient.scale-evaluation.backlog.project-ids}'.split(',')}")
    private List<Long> scaleEvaluationBacklogProjectIdList;

    @Value("${user.health.scale.center.setting:false}")
    private Boolean userHealthScaleCenterSetting;
}
