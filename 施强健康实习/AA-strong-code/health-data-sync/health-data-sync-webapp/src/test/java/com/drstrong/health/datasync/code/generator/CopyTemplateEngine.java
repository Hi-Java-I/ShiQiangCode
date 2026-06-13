package com.drstrong.health.datasync.code.generator;

import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.Map;

public class CopyTemplateEngine extends VelocityTemplateEngine {
    @Override
    public Map<String, Object> getObjectMap(TableInfo tableInfo) {
        Map<String, Object> map =  super.getObjectMap(tableInfo);
        map.put("baseEntity",map.get("entity").toString().replace("HaiNanCopy",""));
        return map;
    }
}
