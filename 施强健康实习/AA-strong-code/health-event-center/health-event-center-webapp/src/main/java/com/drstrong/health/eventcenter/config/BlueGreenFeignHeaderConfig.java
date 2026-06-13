package com.drstrong.health.eventcenter.config;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.eventcenter.constants.MqFeignConstant;
import com.drstrong.health.gray.common.properties.StrongGrayCoreProperties;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Configuration
@Slf4j
public class BlueGreenFeignHeaderConfig implements RequestInterceptor {

    @Value("${blue.green.time.span}")
    private Integer timeSpan;

    @Value("${blue.green.authorization}")
    private String authorization;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        //处理请求头信息
        if (null != requestTemplate.body()) {
            int length = requestTemplate.body().length;
            if (0 < length) {
                String body = new String(requestTemplate.body());
                BaseMessage baseMessage = JSONObject.parseObject(body, BaseMessage.class);
                if (baseMessage != null) {
                    //环境标识 用户标识
                    requestTemplate.header(GlobalConstant.UC_USER_ID_KEY, timeSpanJudgment(baseMessage));
                    requestTemplate.header(GlobalConstant.ENV_KEY, grayTimeSpanJudgment(baseMessage));
                }
                //授权标识
                requestTemplate.header("Authorization", authorization);
            }
        }
    }


    /**
     * 对时间跨度进行判断
     */
    private String timeSpanJudgment(BaseMessage baseMessage) {
        long now = System.currentTimeMillis();
        //若时间跨度为-1，则传自带环境变量，默认时间跨度1天
        if (timeSpan.equals(MqFeignConstant.CLOSE_TIME_SPAN) || baseMessage.getCreateTime() == null) {
            return baseMessage.getEnv();
        } else {
            long span = now - baseMessage.getCreateTime();
            return span > timeSpan ? StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV : baseMessage.getEnv();
        }
    }


    private String grayTimeSpanJudgment(BaseMessage baseMessage) {
        try {
            long now = System.currentTimeMillis();
            //若时间跨度为-1，则传自带环境变量，默认时间跨度1天
            if (timeSpan.equals(MqFeignConstant.CLOSE_TIME_SPAN) || baseMessage.getCreateTime() == null) {
                return Optional.ofNullable(baseMessage).map(BaseMessage::getTargetEnv).orElse(StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV);
            } else {
                long span = now - baseMessage.getCreateTime();
                return span > timeSpan ? StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV : Optional.of(baseMessage).map(BaseMessage::getTargetEnv).orElse(StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV);
            }
        } catch (Exception e) {
            log.error("获取灰度环境标识异常", e);
            return StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV;
        }
    }
}
