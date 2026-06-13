package com.drstrong.health.datasync.utils;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ClassUtils;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Slf4j
public class FieldUtil {
    public static QueryWrapper<?> getPrimaryQuery(Object t){
        QueryWrapper<?> queryWrapper = new QueryWrapper<>();
        Field field = getPrimaryField(t.getClass());
        field.setAccessible(true);
        try {
            queryWrapper.eq(getPrimaryField(t.getClass()).getAnnotation(TableId.class).value(),field.get(t));
        } catch (IllegalAccessException e) {
            log.error("获取字段失败  message:{}",e.getMessage());
            throw new RuntimeException(e);
        }
        return queryWrapper;
    }

    public static Field getPrimaryField(Class<?> clazz){
        List<Field> fields = getAllFields(clazz);
        List<Field> primaryFields = new ArrayList<>();
        for (Field field : fields){
            if (field.isAnnotationPresent(TableId.class)){
                TableId annotation = field.getAnnotation(TableId.class);
                if (annotation.type() != IdType.NONE) log.warn("@TableId 主要设置 type = IdType.NONE Clazz:{}",clazz.getName());
                primaryFields.add(field);
            }
        }
        Assert.isFalse(primaryFields.size() != 1,()->new BusinessException("请设置正确的 @TableId"+clazz.getName()));
        return primaryFields.get(0);
    }
    public static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fieldList = ReflectionKit.getFieldList(ClassUtils.getUserClass(clazz));
        return fieldList.stream()
                .filter(field -> {
                    /* 过滤注解非表字段属性 */
                    TableField tableField = field.getAnnotation(TableField.class);
                    return (tableField == null || tableField.exist());
                }).collect(toList());
    }
}
