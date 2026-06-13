package com.drstrong.health.datasync.annotation;

import com.baomidou.mybatisplus.extension.activerecord.Model;


import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface SourceTable {
    Class<? extends Model> value();

}
