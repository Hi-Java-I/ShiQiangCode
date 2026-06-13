package com.drstrong.health.im.config;

import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.service.impl.RateLimiterHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/9/5
 */
@Component
@Slf4j
public class RateLimiterRunner implements ApplicationRunner {

    @Autowired
    private RateLimiterHandler handler;

    @Override
    public void run(ApplicationArguments args) {
        log.info("batchSendMsgRateLimiter令牌桶初始化");
        handler.initToken(CommonConstant.BATCH_SEND_MSG);
    }

}
