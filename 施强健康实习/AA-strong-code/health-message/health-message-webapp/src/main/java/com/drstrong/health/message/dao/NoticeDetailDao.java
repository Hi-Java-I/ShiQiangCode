package com.drstrong.health.message.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.message.entity.NoticeDetail;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author zws
 */
@Repository
@Mapper
public interface NoticeDetailDao extends BaseMapper<NoticeDetail> {
}