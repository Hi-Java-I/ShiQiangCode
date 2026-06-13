package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.im.entity.MessageOperationStats;
import com.drstrong.health.im.mapper.MessageOperationStatsMapper;
import com.drstrong.health.im.service.IMessageOperationStatsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MessageOperationStatsServiceImpl extends ServiceImpl<MessageOperationStatsMapper, MessageOperationStats>
    implements IMessageOperationStatsService {

    @Override
    public MessageOperationStats getByMsgId(Long msgId) {
        if (msgId == null || msgId <= 0) {
            return null;
        }
        return  this.getOne(Wrappers.<MessageOperationStats>lambdaQuery().eq(MessageOperationStats::getMsgId, msgId).last("limit 1"));
    }

}