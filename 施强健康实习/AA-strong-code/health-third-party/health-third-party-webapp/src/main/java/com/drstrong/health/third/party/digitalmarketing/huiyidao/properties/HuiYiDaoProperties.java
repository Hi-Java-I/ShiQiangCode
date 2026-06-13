package com.drstrong.health.third.party.digitalmarketing.huiyidao.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Author Zan
 * @Create 2025/3/27 9:16
 * @ClassName: HuiYiDaoProperties
 * @Description : 慧医道配置参数
 */
@Data
@Component
public class HuiYiDaoProperties {

    @Value("${huiyidao.authKey:sq_auth_key}")
    private String authKey;

    @Value("${huiyidao.authSecret:QV^Jg1K$UC3gzP7r}")
    private String authSecret;

    @Value("${huiyidao.baseUrl:https://szh-simcereresearch.aihuoshi.net}")
    private String baseUrl;

    @Value("${huiyidao.registerUrl:/v1/register/}")
    private String registerUrl;

    @Value("${huiyidao.registerCheckUrl:/v1/register_check/}")
    private String registerCheckUrl;

    @Value("${huiyidao.projectUserInfoUrl:/v1/project_user_info/}")
    private String projectUserInfoUrl;

    @Value("${huiyidao.projectRewardInfo:/v1/project_reward_info/}")
    private String projectRewardInfoUrl;
}
