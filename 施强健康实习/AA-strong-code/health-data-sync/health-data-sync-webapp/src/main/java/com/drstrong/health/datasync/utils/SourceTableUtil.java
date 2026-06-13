package com.drstrong.health.datasync.utils;

import cn.hutool.core.util.ClassUtil;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SourceTableUtil {

    public static Map<Class<?>, Set<Class<?>>> getAllClassMap(){
        // key: 当前来源数据实体类.class  value: 目标数据实体类.class
        Map<Class<?>,Set<Class<?>>> modelSetMap = new HashMap<>();
        try {
            // 获取包名下所有类
            Set<Class<?>> classes = ClassUtil.scanPackage("com.drstrong.health.datasync");
            for(Class<?> c:classes){
                SourceTable sourceTable =   c.getAnnotation(SourceTable.class);
                if (sourceTable != null){
                    // 注解在非model的类上 失效
                    if (!c.getSuperclass().equals(Model.class)) continue;
                    Class<?> key = sourceTable.value();
                    Set<Class<?>> toServiceSet = modelSetMap.get(key);
                    if (toServiceSet == null)  toServiceSet = new HashSet<>();
                    toServiceSet.add(c);
                    modelSetMap.put(key,toServiceSet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return modelSetMap;
    }

}
