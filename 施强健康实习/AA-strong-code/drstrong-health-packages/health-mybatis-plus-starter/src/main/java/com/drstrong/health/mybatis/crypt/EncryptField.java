package com.drstrong.health.mybatis.crypt;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface EncryptField {
   EncryptTypeEnum algorithm() default EncryptTypeEnum.AES;

   String coveredBy() default "";
}
