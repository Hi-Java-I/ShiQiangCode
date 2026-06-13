package com.naiterui.ehp.bs.cms.common.config;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import feign.Util;
import feign.codec.Decoder;
import feign.codec.ErrorDecoder;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 *      此配置会解析ResponseVO中的data， 如果确定返回值为Object，那么可直接用对象接受，可不使用List，
 *      如果需要抛出异常，那么直接在feign定义的方法throws BusinessException，即可捕获到对应异常
 *
 *      注意：此类如果被spring的上下文扫描到了（加了@Configuration注解），那么就是一个全局的配置，对所有的FeignClient都生效
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-05-31 10:15
 * @since 1.0.0
 */
@Slf4j
public class BusinessFeignClientsConfiguration {

    private ObjectMapper objectMapper = JsonMapper.getInstance();


    @Bean
    public Decoder decoder() {
        return (response, type) -> {
            String json = Util.toString(response.body().asReader());
            ResolvableType resolvableType = ResolvableType.forType(type);
            Class<?> resolve = resolvableType.resolve();
            //判断type 类型，如果是ResponseVO,那么直接返回
            if (ResponseVO.class.equals(resolve) || PageResult.class.equals(resolve) || Result.class.equals(resolve)) {
                JavaType javaType = this.getJavaType(type);
                return this.toObject(json, javaType);
            }

            JavaType javaType;
            if (List.class.equals(resolve)) {
                //如果是基本类型，那么获取class，在判断结果是否为null，如果是null，则直接返回，否则get 0返回
                JavaType resolvableJavaType = this.getJavaType(resolvableType.getType());
                javaType = this.getJavaType(ResponseVO.class, resolvableJavaType);

            } else {
                ResolvableType[] generics = resolvableType.getGenerics();
                JavaType[] parameterTypes = Arrays.stream(generics)
                                                  .map(generic -> this.getJavaType(generic.getType()))
                                                  .toArray(JavaType[]::new);
                if (ArrayUtils.isEmpty(parameterTypes)) {
                    javaType = this.getJavaType(ResponseVO.class, this.getJavaType(List.class, this.getJavaType(resolvableType.getType())));
                } else {
                    javaType = this.getJavaType(ResponseVO.class, parameterTypes);
                }

            }

            ResponseVO<?> responseVO = this.toObject(json, javaType);
            if (responseVO.getCode() != 0) {
                log.error("调用接口业务异常 url:{} code:{} msg:{}", response.request().url(), responseVO.getCode(), responseVO.getMsg());
            }

            Object data = responseVO.getData();
            if (data == null) {
                return null;
            }

            //如果是list,那么获取list的泛型，然后直接返回
            if (List.class.equals(resolve)) {
                return data;
            }

            // 如果接收的是list，那么直接返回，如果接收的是普通vo，那么get 0
            if (data instanceof List) {
                List<?> datas = (List<?>) data;
                if (CollectionUtils.isEmpty(datas)) {
                    return null;
                }
                return datas.get(0);
            }
            return data;
        };
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            // 获取原始的返回内容
            try {
                String json = Util.toString(response.body().asReader());
                ResponseVO<Object> responseVO = this.toObject(json, new ParameterizedTypeReference<ResponseVO<Object>>() {
                });
                return new BusinessException(responseVO.getCode(), responseVO.getMsg());
            } catch (IOException e) {
                return new BusinessException(e.getMessage(), e);
            }
        };
    }

    private JavaType getJavaType(Type type) {
        TypeFactory typeFactory = this.objectMapper.getTypeFactory();
        return typeFactory.constructType(type);
    }

    @SuppressWarnings("SameParameterValue")
    private JavaType getJavaType(Class<?> collectionClass, JavaType... parameterTypes) {
        TypeFactory typeFactory = this.objectMapper.getTypeFactory();
        return typeFactory.constructParametricType(collectionClass, parameterTypes);
    }

    @SuppressWarnings("SameParameterValue")
    private JavaType getJavaType(Class<? extends Collection> collectionClass, JavaType elementType) {
        TypeFactory typeFactory = this.objectMapper.getTypeFactory();
        return typeFactory.constructCollectionType(collectionClass, elementType);
    }

    private <T> T toObject(String json, ParameterizedTypeReference<T> responseTypeReference) throws IOException {
        Type type = responseTypeReference.getType();
        JavaType javaType = this.getJavaType(type);
        return this.toObject(json, javaType);
    }

    private <T> T toObject(String json, JavaType javaType) throws IOException {
        return this.objectMapper.readValue(json, javaType);
    }

}