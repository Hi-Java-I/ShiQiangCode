package com.drstrong.health.redis.annotation;

import com.drstrong.health.redis.selector.NoRepeatSubmitSelector;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 打开防重复提交注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Documented
@Import({NoRepeatSubmitSelector.class})
public @interface EnableNoRepeatSubmit {

}
