package com.drstrong.health.common.serializer;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * @description: 将分转换成元
 * 可以在属性字段上加上@JsonSerialize(using = Fen2YuanFieldSerializer.class)
 * 或者@Fen2Yuan，@Fen2Yuan可以设置不同的转换模式
 * @author: Mars
 * @date: 2021/9/9 7:52
 */
public class Fen2YuanFieldSerializer extends StdSerializer<Integer> implements ContextualSerializer {

    private static final long serialVersionUID = -6171864107747220506L;

    private final String pattern;

    @SuppressWarnings("unused")
    public Fen2YuanFieldSerializer() {
        super(Integer.class);
        this.pattern = "###,##0.00";
    }


    private Fen2YuanFieldSerializer(JavaType type, String pattern) {
        super(type);
        this.pattern = pattern;
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        Fen2Yuan fen2Yuan = property.getAnnotation(Fen2Yuan.class);
        if (fen2Yuan != null) {
            return new Fen2YuanFieldSerializer(property.getType(), fen2Yuan.pattern());
        }
        return null;
    }

    @Override
    public void serialize(Integer value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (value == null) {
            gen.writeObject(value);
        } else {
            BigDecimal fen = BigDecimal.valueOf(value);
            gen.writeObject(new DecimalFormat(this.pattern).format(fen.divide(BigDecimal.valueOf(100))));
        }
    }
}