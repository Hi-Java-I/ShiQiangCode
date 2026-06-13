package com.drstrong.health.datasync.annotation;
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Documented
public @interface EhpJoins {
    EhpJoin[] value();
}
