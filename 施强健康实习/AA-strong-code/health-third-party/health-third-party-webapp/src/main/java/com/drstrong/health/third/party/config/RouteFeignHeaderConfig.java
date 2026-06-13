package com.drstrong.health.third.party.config;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.GlobalConstant;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class RouteFeignHeaderConfig implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        if (null == requestTemplate.body() || requestTemplate.body().length <=0 ) {
            return;
        }
        String json = new String(requestTemplate.body());
        if (json.startsWith("[")) {
            return;
        }
        try {
            String env = JSONObject.parseObject(new String(requestTemplate.body())).getString("env");
            String targetEnv = JSONObject.parseObject(new String(requestTemplate.body())).getString("targetEnv");
            log.info("env:{},targetEnv:{}", env, targetEnv);
            if (StringUtils.isNotBlank(env)) {
                requestTemplate.header(GlobalConstant.UC_USER_ID_KEY, env);
                requestTemplate.header(GlobalConstant.ENV_KEY, targetEnv);
            }
        } catch (Exception e) {
            // 修复json转换异常
            log.error("获取环境参数错误", e);
        }
    }
}