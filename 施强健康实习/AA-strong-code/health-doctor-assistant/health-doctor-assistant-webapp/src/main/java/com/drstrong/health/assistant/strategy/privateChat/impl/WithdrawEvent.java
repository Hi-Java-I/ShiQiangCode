package com.drstrong.health.assistant.strategy.privateChat.impl;

import com.drstrong.health.assistant.dao.DaWorkChatRelationDao;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.strategy.privateChat.IPrivateChatStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component("WithdrawEvent")
public class WithdrawEvent implements IPrivateChatStrategy {

    @Resource
    private DaWorkChatRelationDao relationDao;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Override
    public Result<Void> generateEvent(ChatEventRequest request) {
        log.info("作废撤回会话数据：{}"+ request);
        //清除redis记录
        redisTemplate.delete(request.getAssistantPatientGroupId());
        relationDao.invalidMsg(request.getMsgId());
        return  Result.success();
    }


}
