package com.drstrong.health.user.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;

@Component
public class MyObjectHandler implements MetaObjectHandler {
    // 插入时的填充策略
    @Override
    public void insertFill(MetaObject metaObject) {
        setFieldValByName(metaObject, "createdAt");
        setFieldValByName(metaObject, "changedAt");
        this.setFieldValByName("delFlag", 0, metaObject);
    }

    // 更新时的填充策略
    @Override
    public void updateFill(MetaObject metaObject) {
        setFieldValByName(metaObject, "changedAt");
    }

    private void setFieldValByName(MetaObject metaObject, String fieldName) {
        Class<?> aClass = metaObject.getGetterType(fieldName);
        if (aClass.isAssignableFrom(Date.class)) {
            this.strictInsertFill(metaObject, fieldName, Date.class, new Date()); // 起始版本 3.3.0(推荐使用)
        } else if (aClass.isAssignableFrom(LocalDateTime.class)) {
            this.strictInsertFill(metaObject, fieldName, LocalDateTime.class, LocalDateTime.now()); // 起始版本 3.3.0(推荐使用)
        }
    }
}
