package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.im.entity.MessageOperationStats;

public interface IMessageOperationStatsService extends IService<MessageOperationStats> {

    MessageOperationStats getByMsgId(Long msgId);

}