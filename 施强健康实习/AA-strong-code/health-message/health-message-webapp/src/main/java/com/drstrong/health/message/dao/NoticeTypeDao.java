package com.drstrong.health.message.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.message.entity.NoticeType;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@Mapper
public interface NoticeTypeDao extends BaseMapper<NoticeType> {
}