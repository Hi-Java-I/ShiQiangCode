package com.drstrong.health.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.im.entity.MessageOperationStats;
import org.apache.ibatis.annotations.Param;

public interface MessageOperationStatsMapper extends BaseMapper<MessageOperationStats> {

    MessageOperationStats recountMessageStats(@Param("msgId") Long msgId);
}