package com.drstrong.health.log.utils;

import brave.Tracer;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author Mars
 * @description 日志跟踪工具类
 * @createDate 2021/11/24 19:08
 */
public class TraceUtil {

    private static Tracer tracer;

    @Autowired
    public TraceUtil(Tracer tracer) {
        TraceUtil.tracer = tracer;
    }

    public static String getTraceIdString() {
        if (Objects.isNull(tracer) || Objects.isNull(tracer.currentSpan()) || Objects.isNull(tracer.currentSpan().context())) {
            return "";
        }
        return tracer.currentSpan().context().traceIdString();
    }

    public static String getSpanIdString() {
        if (Objects.isNull(tracer) || Objects.isNull(tracer.currentSpan()) || Objects.isNull(tracer.currentSpan().context())) {
            return "";
        }
        return tracer.currentSpan().context().spanIdString();
    }

}
