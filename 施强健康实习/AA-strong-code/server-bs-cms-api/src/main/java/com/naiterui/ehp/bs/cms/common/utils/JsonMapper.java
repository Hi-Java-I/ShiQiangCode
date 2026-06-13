package com.naiterui.ehp.bs.cms.common.utils;

import java.io.IOException;
import java.util.TimeZone;

import javax.servlet.http.HttpServletResponse;

import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * 简单封装Jackson，实现JSON String<->Java Object的Mapper.
 * 封装不同的输出风格, 使用不同的builder函数创建实例.
 *
 * @date 2017年09月09日
 * @since 1.0.0
 */
@SuppressWarnings("unused")
@Slf4j
public class JsonMapper extends ObjectMapper {

    private static final long serialVersionUID = 1247453319043173966L;

    /**
     * The constant MAPPER.
     */
    private static final JsonMapper MAPPER = new JsonMapper(Include.NON_EMPTY);

    /**
     * Instantiates a new Json MAPPER.
     */
    public JsonMapper() {
        this(Include.NON_EMPTY);
    }

    /**
     * Instantiates a new Json MAPPER.
     *
     * @param include the include
     */
    public JsonMapper(Include include) {

        // 设置输出时包含属性的风格
        if (include != null) {
            this.setSerializationInclusion(include);
        }

        // 允许单引号、允许不带引号的字段名称
        this.enableSimple();

        // 设置输入时忽略在JSON字符串中存在但Java对象实际没有的属性
        this.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        // 设置时区 getTimeZone("GMT+8:00")
        this.setTimeZone(TimeZone.getDefault());
    }

    /**
     * 创建只输出非Null且非Empty(如List.isEmpty)的属性到Json字符串的Mapper,建议在外部接口中使用.
     *
     * @return the instance
     */
    @SuppressWarnings("SameReturnValue")
    public static JsonMapper getInstance() {
        return MAPPER;
    }

    /**
     * 对象转换为JSON字符串
     *
     * @param object the object
     *
     * @return the string
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    public static String toJson(Object object) throws JsonProcessingException {
        return JsonMapper.getInstance().toJsonString(object);
    }

    public static void toJson(HttpServletResponse response, Object object) {
        try {
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(JsonMapper.toJson(object));
        } catch (IOException e) {
            log.error("页面输出json失败", e);
        }
    }

    /**
     * JSON字符串转换为对象
     *
     * @param <T>        the type parameter
     * @param jsonString the json string
     * @param clazz      the clazz
     *
     * @return the t
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    public static <T> T fromJsonString(String jsonString, Class<T> clazz) throws IOException {
        return JsonMapper.getInstance().fromJson(jsonString, clazz);
    }

    /**
     * Object可以是POJO，也可以是Collection或数组。
     * 如果对象为Null, 返回"null".
     * 如果集合为空集合, 返回"[]".
     *
     * @param object the object
     *
     * @return the string
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    private String toJsonString(Object object) throws JsonProcessingException {
        return this.writeValueAsString(object);
    }

    /**
     * 反序列化POJO或简单Collection如List<String>.
     * 如果JSON字符串为Null或"null"字符串, 返回Null.
     * 如果JSON字符串为"[]", 返回空集合.
     * 如需反序列化复杂Collection如List<MyBean>, 请使用fromJson(String,JavaType)
     *
     * @param <T>        the type parameter
     * @param jsonString the json string
     * @param clazz      the clazz
     *
     * @return the t
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    private <T> T fromJson(String jsonString, Class<T> clazz) throws IOException {

        if (StringUtils.isEmpty(jsonString)) {
            return null;
        }
        return this.readValue(jsonString, clazz);
    }

    /**
     * 允许单引号
     * 允许不带引号的字段名称
     *
     * @date 2017年09月09日
     * @since 1.0.0
     */
    private void enableSimple() {
        this.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        this.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
    }

    /**
     * 取出Mapper做进一步的设置或使用其他序列化API.
     *
     * @return the MAPPER
     */
    public ObjectMapper getMapper() {
        return this;
    }

}
