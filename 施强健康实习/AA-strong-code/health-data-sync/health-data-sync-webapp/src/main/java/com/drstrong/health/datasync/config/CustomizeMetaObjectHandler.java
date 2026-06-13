package com.drstrong.health.datasync.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;

/**
 * 创建时间和修改时间自动插入的组件
 *
 * @author liuqiuyi
 * @date 2022/8/3 13:51
 */
public class CustomizeMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        this.setFieldValByName("createdAt", LocalDateTime.now(), metaObject);
        this.setFieldValByName("changedAt", LocalDateTime.now(), metaObject);
        this.setFieldValByName("delFlag", 0, metaObject);
        this.setFieldValByName("version", 0, metaObject);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.setFieldValByName("changedAt", LocalDateTime.now(), metaObject);
    }
}