package com.drstrong.health.common.utils;

import static com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_NUMERIC_LEADING_ZEROS;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * 转换json工具类，目前只提供{@link JacksonMapper#toObject(String, ParameterizedTypeReference)} 和 {@link JacksonMapper#toJson(Object)}方法，其余方法全部标记废弃
 *
 * @author guoyongxiang
 */
@SuppressWarnings("unused")
public class JacksonMapper extends ObjectMapper {

    private static final Logger LOGGER = LoggerFactory.getLogger(JacksonMapper.class);

    private static final JacksonMapper OBJECT_MAPPER = new JacksonMapper();
    private static final long serialVersionUID = 8021069890967252247L;

    private JacksonMapper() {
        super.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        super.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        //允许单引号
        super.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        //允许出现特殊字符和转义符
        super.configure(JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
        super.enable(ALLOW_NUMERIC_LEADING_ZEROS);
        super.registerModule(new JavaTimeModule());
    }

    /**
     * Object to Json String
     *
     * @param obj
     *
     * @return
     */
    public static String toJson(Object obj) throws IOException {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            LOGGER.error("json 转换异常 json:{}", obj, e);
            throw new IOException(String.format("json转换异常 Class:%s", obj.getClass()));
        }
    }

    public static <T> T toObject(String json, ParameterizedTypeReference<T> responseTypeReference) throws IOException {
        Type type = responseTypeReference.getType();
        JavaType javaType = JacksonMapper.getJavaType(type);
        try {
            return OBJECT_MAPPER.readValue(json, javaType);
        } catch (IOException e) {
            LOGGER.error("json 转换异常 type:{} json:{}", type, json, e);
            throw new IOException(String.format("json转换异常 json:%s", json), e);
        }
    }

    private static JavaType getJavaType(Type type) {
        TypeFactory typeFactory = OBJECT_MAPPER.getTypeFactory();
        return typeFactory.constructType(type);
    }

    @Deprecated
    public static ObjectMapper getInstance() {
        return OBJECT_MAPPER;
    }


    /**
     * Json to List
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param <T>
     * @param json
     * @param clazz
     * @param mapper
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> List<T> toList(String json, Class<T> clazz, ObjectMapper mapper) throws IOException {
        List<T> list = mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(ArrayList.class, clazz));
        return list;
    }

    /**
     * Json to List
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param <T>
     * @param json
     * @param clazz
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> List<T> toList(String json, Class<T> clazz) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return toList(json, clazz, mapper);
    }

    /**
     * Json String to Object<br>
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     * <p>
     * String json = "..."; ObjectMapper OBJECT_MAPPER = JacksonMapper.getInstance();<br>
     * YourBean bean = OBJECT_MAPPER.readValue(json, new YourBean().getClass());
     *
     * @param json
     * @param clazz
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(String json, Class<T> clazz, ObjectMapper mapper) throws IOException {
        return mapper.readValue(json, clazz);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     * @param valueType
     * @param <T>
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(String json, TypeReference<T> valueType) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return toObj(json, valueType, mapper);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     * @param valueType
     * @param mapper
     * @param <T>
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(String json, TypeReference<T> valueType, ObjectMapper mapper) throws IOException {
        // OBJECT_MAPPER.getTypeFactory()
        return mapper.readValue(json, valueType);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     * <p>
     * Json String to Object<br>
     * String json = "..."; ObjectMapper OBJECT_MAPPER = JacksonMapper.getInstance();<br>
     * YourBean bean = OBJECT_MAPPER.readValue(json, new YourBean().getClass());
     *
     * @param json
     * @param clazz
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(String json, Class<T> clazz) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return toObj(json, clazz, mapper);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     * JsonNode to Object
     *
     * @param node
     * @param clazz
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(JsonNode node, Class<T> clazz, ObjectMapper mapper) throws IOException {
        return mapper.readValue(node.toString(), clazz);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param node
     * @param clazz
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toObj(JsonNode node, Class<T> clazz) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return toObj(node.toString(), clazz, mapper);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static JsonNode toNode(String json, ObjectMapper mapper) throws IOException {
        return mapper.readTree(json);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static JsonNode toNode(String json) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return toNode(json, mapper);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param obj
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static JsonNode toNode(Object obj) throws IOException {
        String json = toJson(obj);
        return toNode(json);
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     * @param clazzK
     * @param clazzV
     * @param <K>
     * @param <V>
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <K, V> Map<K, V> toMap(String json, Class<K> clazzK, Class<V> clazzV) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return mapper.readValue(json, mapper.getTypeFactory().constructMapLikeType(Map.class, clazzK, clazzV));
    }

    /**
     * 方法已经废弃，请使用{@link JacksonMapper#toObject(String, ParameterizedTypeReference)}
     *
     * @param json
     * @param parametrized
     * @param parameterClasses
     * @param <T>
     *
     * @return
     *
     * @throws IOException
     */
    @Deprecated
    public static <T> T toType(String json, Class<T> parametrized, Class... parameterClasses) throws IOException {
        ObjectMapper mapper = JacksonMapper.getInstance();
        return mapper.readValue(json, mapper.getTypeFactory().constructParametricType(parametrized, parameterClasses));
    }

}
