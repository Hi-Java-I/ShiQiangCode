package com.drstrong.health.user.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

final public class FenToYuanSerializer extends JsonSerializer<Integer> {
    private static final BigDecimal DIVIDENUM = new BigDecimal(100);

    private static final String DEFAULT_VALUE = "0";

    @Override
    public void serialize(Integer fen, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        String yuan = Objects.isNull(fen) ? DEFAULT_VALUE : new BigDecimal(fen).divide(DIVIDENUM).toString();
        jsonGenerator.writeString(yuan);
    }
}

