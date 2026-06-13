package cn.strong.letao.work.order.facade.oaworkflow.common.util;

import cn.strong.letao.work.order.config.MqProperties;
import feign.Feign;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import feign.querymap.BeanQueryMapEncoder;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;

/**
 * OA 工作流前缀
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/20 上午10:23
 */
public final class OaWorkflowUtil {

    /**
     * 地址前缀
     */
    private static final String URL_PREFIX = "https://webapp.leke.cn/proxy/oa";

    public static final String MQ_DESTINATION = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_COMPLETE_OA_TAG;

    private OaWorkflowUtil() {
    }

    public static <T> T buildFeignApi(Class<T> clazz, String ticket) {
        return Feign.builder()
                .encoder(new JacksonEncoder())
                .decoder(new JacksonDecoder())
                .requestInterceptor(new AuthInterceptor().setTicket(ticket))
                .queryMapEncoder(new BeanQueryMapEncoder())
                .target(clazz, URL_PREFIX);
    }

    /**
     * 授权认证拦截器
     */
    @Accessors(chain = true)
    @Data
    private static class AuthInterceptor implements RequestInterceptor {

        private String ticket;

        @Override
        public void apply(RequestTemplate template) {
            if (StringUtils.isNotEmpty(ticket)) {
                // 设置 cookie
                template.header(HttpHeaders.COOKIE, "ticket=" + ticket);
            }
        }
    }
}
