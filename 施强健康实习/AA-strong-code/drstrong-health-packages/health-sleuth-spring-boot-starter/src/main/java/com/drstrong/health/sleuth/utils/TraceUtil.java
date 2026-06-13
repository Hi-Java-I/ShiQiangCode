package com.drstrong.health.sleuth.utils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.gray.common.context.StrongGrayRequestContextHolder;
import com.drstrong.health.gray.common.properties.StrongGrayCoreProperties;
import com.drstrong.health.sleuth.constants.SleuthConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/7/28 19:38
 */
@Slf4j
public class TraceUtil {
    public static final String APPLICATION_NAME_KEY = "spring.application.name";
    public static final String APPLICATION_ENV_NAME_KEY = "spring.cloud.nacos.discovery.metadata.env";
    public static final String VERSION_KEY = "v";
    public static final Integer REQUEST_ID_LENGTH = 32;

    private TraceUtil() {

    }

    // 生成requestId的策略
    public static String generateRequestId() {
        return RandomUtil.randomString(REQUEST_ID_LENGTH);
    }

    /**
     * 获取当前服务名
     * @return
     */
    public static String getCurrentServiceName() {
        try {
            return SpringContextUtil.getBean(Environment.class).getProperty(APPLICATION_NAME_KEY, SleuthConstant.UNKNOWN);
        } catch (Exception e) {
            log.error("TraceUtil获取当前服务名失败", e);
            return SleuthConstant.UNKNOWN;
        }
    }

    /**
     * 获取当前环境的运行信息 蓝绿 ENV
     * @return
     */
    public static String getCurrentEnv() {
        try {
            String env = "2";
            if (StrUtil.isNotBlank(env)) {
                List<String> split = StrUtil.split(env, StrUtil.DASHED);
                // 运维要求：生产环境env带v，测试环境不带
                return StrUtil.removePrefixIgnoreCase(split.get(split.size() - 1), VERSION_KEY);
            } else {
                return SleuthConstant.UNKNOWN;
            }
        } catch (Exception e) {
            log.error("TraceUtil获取当前环境信息失败", e);
            return SleuthConstant.UNKNOWN;
        }
    }


    public static String getGrayCurrentEnv() {
        try {
            String env;
            env = System.getProperty(APPLICATION_ENV_NAME_KEY, CharSequenceUtil.EMPTY);
            if (CharSequenceUtil.isEmpty(env)) {
                env = System.getProperty(SleuthConstant.ENV_KEY, SleuthConstant.UNKNOWN);
            }
            List<String> split = CharSequenceUtil.split(env, StrPool.DASHED);
            // 运维要求：生产环境env带v，测试环境不带
            return CharSequenceUtil.removePrefixIgnoreCase(split.get(split.size() - 1), VERSION_KEY);
        } catch (Exception e) {
            log.error("TraceUtil获取当前环境信息失败", e);
            return SleuthConstant.UNKNOWN;
        }
    }

    /**
     * 获取的环境信息
     * 1.获取请求头中的信息
     * 2.获取灰度上下文中的信息
     * 3.default
     * @return
     */
    public static String getTargetEnv() {
        try {
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String envHeader = Optional.ofNullable(requestAttributes).map(ServletRequestAttributes::getRequest).map(x -> x.getHeader(StrongGrayCoreProperties.GRAY_GLOBAL_LABEL)).orElse(CharSequenceUtil.EMPTY);
            if (CharSequenceUtil.isEmpty(envHeader)) {
                envHeader = Optional.ofNullable(StrongGrayRequestContextHolder.getCurrentContext()).map(x -> x.get(StrongGrayCoreProperties.GRAY_GLOBAL_LABEL)).orElse(CharSequenceUtil.EMPTY);
                if (CharSequenceUtil.isEmpty(envHeader)) {
                    envHeader = StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV;
                }
            }
            return envHeader;
        } catch (Exception e) {
            log.error("无法获取targetEnv信息, 返回默认环境", e);
            return StrongGrayCoreProperties.GRAY_GLOBAL_DEFAULT_ENV;
        }
    }

    public static String getServiceNameAndEnv() {
        return String.format("%s(%s)", getCurrentServiceName(), getGrayCurrentEnv());
    }
}
