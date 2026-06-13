package com.drstrong.health.common.serializer;

import com.drstrong.health.common.annotation.DecimalConvert;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.math.BigDecimal;

public class DecimalSerializer extends StdSerializer<Object> implements ContextualSerializer {


    private static final long serialVersionUID = -832341537458072003L;

    private DecimalConvert decimalConvert;

    private DecimalSerializer(DecimalConvert decimalConvert) {
        this();
        this.decimalConvert = decimalConvert;
    }

    @SuppressWarnings("WeakerAccess")
    public DecimalSerializer() {
        super(Object.class);
    }

    @Override
    public JsonSerializer<Object> createContextual(SerializerProvider prov, BeanProperty property) {
        DecimalConvert decimalConvert = property.getAnnotation(DecimalConvert.class);
        if (decimalConvert != null) {
            return new DecimalSerializer(decimalConvert);
        }
        return null;
    }

    @Override
    public void serialize(Object obj, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (obj instanceof BigDecimal) {
            BigDecimal bigDecimal = (BigDecimal) obj;
            gen.writeObject(bigDecimal.toString());
        }
    }

}
