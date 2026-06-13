package com.naiterui.ehp.bs.jinshuju.config;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import com.naiterui.ehp.bs.jinshuju.callback.handler.LogCallbackHandler;
import com.naiterui.ehp.bs.jinshuju.callback.handler.WxmpCallbackHandler;
import com.naiterui.ehp.bs.jinshuju.callback.router.CallbackRouter;
import com.naiterui.ehp.bs.jinshuju.properties.JinshujuProperties;
import com.naiterui.ehp.bs.jinshuju.service.JinshujuService;
import com.naiterui.ehp.bs.jinshuju.service.impl.JinshujuServiceImpl;
import com.naiterui.ehp.bs.jinshuju.util.RestTemplateUtil;
import com.naiterui.ehp.bs.jinshuju.util.SpringContextUtil;

import lombok.AllArgsConstructor;

/**
 * @author gaoliangliang
 */
@Configuration
@AllArgsConstructor
public class JinshujuServiceAutoConfiguration {

    private final JinshujuProperties jinshujuProperties;
    private final LogCallbackHandler logCallbackHandler;
    private final WxmpCallbackHandler wxmpCallbackHandler;

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return RestTemplateUtil.create();
    }

    @Bean
    ApplicationContextAware jinshujuContextAware() {
        return SpringContextUtil::init;
    }

    @Bean
    @ConditionalOnMissingBean
    public JinshujuService jinshujuService() {
        JinshujuService jinshujuService = new JinshujuServiceImpl();
        Map<String, JinshujuProperties.JinshujuConfig> configMap = jinshujuProperties.getConfigs()
                                                                                     .stream()
                                                                                     .collect(Collectors.toMap(
                                                                                             JinshujuProperties.JinshujuConfig::getUid, a -> a));
        jinshujuService.setJinshujuConfigStorage(configMap);
        return jinshujuService;
    }

    @Bean
    @ConditionalOnMissingBean
    public CallbackRouter callbackRouter(JinshujuService jinshujuService) {
        final CallbackRouter newRouter = new CallbackRouter(jinshujuService);

        // 所有金数据回调日志
        newRouter.rule().handler(this.logCallbackHandler).next();

        // 默认都走，需要特殊逻辑，覆盖CallbackRouter类定义
        newRouter.rule().async(false).handler(this.wxmpCallbackHandler).end();

        return newRouter;
    }
}
