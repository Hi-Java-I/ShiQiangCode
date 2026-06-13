package com.drstrong.health.order.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

public class LocalDateTimeTimestampSerializer extends JsonSerializer<LocalDateTime> {

    @Override
    public void serialize(LocalDateTime localDateTime, JsonGenerator jsonGenerator,
                          SerializerProvider serializerProvider) throws IOException {

        LocalDateTime dateTime = Objects.isNull(localDateTime) ? LocalDateTime.now() : localDateTime;
        jsonGenerator.writeString(dateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli() + "");
    }
}