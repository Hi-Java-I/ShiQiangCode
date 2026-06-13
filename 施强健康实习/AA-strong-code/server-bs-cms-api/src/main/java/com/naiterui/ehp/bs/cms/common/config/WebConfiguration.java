package com.naiterui.ehp.bs.cms.common.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.interceptor.PasswordExpireInterceptor;
import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;

/**
 * <pre>
 * mvc配置
 * </pre>
 *
 * @date 2017年09月09日
 * @since 1.0.0
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    /**
     * 创建json转换器
     *
     * @return jackson转换器
     *
     * @date 2017年08月30日
     * @since 1.0.0
     */
    private MappingJackson2HttpMessageConverter mappingJacksonHttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setSupportedMediaTypes(
                Lists.newArrayList(MediaType.APPLICATION_JSON, MediaType.TEXT_HTML, MediaType.TEXT_PLAIN));
        converter.setObjectMapper(new JsonMapper(Include.NON_NULL));
        return converter;
    }

    /**
     * @param converters 转换器
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 将StringHttpMessageConverter的默认编码设为UTF-8
        converters.add(new StringHttpMessageConverter(Charsets.UTF_8));
        // json
        converters.add(this.mappingJacksonHttpMessageConverter());
    }

    /**
     * 拦截器配置
     *
     * @param registry 注册器
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //registry.addInterceptor(new SqlInjectInterceptor());
        registry.addInterceptor(new PasswordExpireInterceptor());
    }

    /**
     * 发现如果继承了WebMvcConfigurationSupport，则在yml中配置的相关内容会失效。
     *
     * @param registry the registry
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/").addResourceLocations("/**");
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 首页
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}