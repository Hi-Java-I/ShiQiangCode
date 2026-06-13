package com.drstrong.health.common.serializer;


import com.drstrong.health.common.annotation.DecimalConvert;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.math.BigDecimal;

public class DecimalDeserialize extends StdDeserializer<Object> implements ContextualDeserializer {

    private DecimalConvert decimalConvert;

    private JavaType javaType;

    private DecimalDeserialize(DecimalConvert decimalConvert, JavaType javaType) {
        this();
        this.decimalConvert = decimalConvert;
        this.javaType = javaType;
    }

    public DecimalDeserialize() {
        super(Object.class);
    }

    @Override
    public Object deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        Object obj = jp.getCodec().readValue(jp, javaType);
        System.out.println(obj.getClass());
        if (obj instanceof String) {
            String str = (String) obj;
            BigDecimal bigDecimal = new BigDecimal(str);
            return bigDecimal;
        }
        return obj;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) throws JsonMappingException {
        DecimalConvert decimalConvert = property.getAnnotation(DecimalConvert.class);
        if (decimalConvert != null) {
            return new DecimalDeserialize(decimalConvert, property.getType());
        }
        return null;
    }


}
