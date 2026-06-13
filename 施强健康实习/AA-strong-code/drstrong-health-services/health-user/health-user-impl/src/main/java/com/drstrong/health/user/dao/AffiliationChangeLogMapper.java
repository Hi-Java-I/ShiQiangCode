package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.AffiliationChangeLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AffiliationChangeLogMapper extends BaseMapper<AffiliationChangeLog> {
    // 可以添加扩展查询方法
}
