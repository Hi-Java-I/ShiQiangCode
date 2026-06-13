package com.naiterui.ehp.bs.cms.common.json;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class FormatOriginalTypeFieldSerializer extends StdSerializer<String> implements ContextualSerializer {

    private FormatOriginalTypeFieldSerializer() {
        super(String.class);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        FormatOriginalType formatOriginalType = property.getAnnotation(FormatOriginalType.class);
        if (formatOriginalType != null) {
            return new FormatOriginalTypeFieldSerializer();
        }
        return null;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (StringUtils.isNumeric(value)) {
            gen.writeObject(Integer.parseInt(value));
        } else {
            gen.writeObject(value);
        }
    }
}
