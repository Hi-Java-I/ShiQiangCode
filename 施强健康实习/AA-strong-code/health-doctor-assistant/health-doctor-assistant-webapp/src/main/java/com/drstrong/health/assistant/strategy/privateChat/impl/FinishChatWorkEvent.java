package com.drstrong.health.assistant.strategy.privateChat.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.DaWorkChatRelationDao;
import com.drstrong.health.assistant.dao.DaWorkOrderDao;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.strategy.privateChat.IPrivateChatStrategy;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component("FinishChatWorkEvent")
public class FinishChatWorkEvent implements IPrivateChatStrategy {
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private DaWorkChatRelationDao relationDao;
    @Value("${rocketmq.doctor.assistant.docking.event.topic}")
    private String privateChatTopic;
    @Autowired
    MqMessageHandler mqMessageHandler;
    @Autowired
    private DaWorkOrderDao daWorkOrderDao;
    @Override
    public Result<Void> generateEvent(ChatEventRequest request) {
        //15分钟后   应该角色是bd/医助
//        Boolean groupExist = redisTemplate.hasKey(request.getAssistantPatientGroupId());
//        log.info("FinishChatWorkEvent:通过群组查询是否有15分钟内未回复患者数据:{},{}",request.getAssistantPatientGroupId(),groupExist);
//        if (groupExist){//在redis中有缓存  作废记录数据
//           Boolean updateRecord =  updateRecord(request);
//           log.info("群组在redis中有缓存 未生成工单  作废记录数据：{}",updateRecord);
//            return Result.success();
//        }
        //查询记录数据，有，工单也已生成 ，发送工单完成事件
        DaWorkChatRelationEntity entity = getChatRecord(request);
        log.info("查询记录数据 entity：{}",entity);
        if (entity != null){
            //如果类型是医助，查询是否有医助对应工单
//             List<DaWorkOrderEntity> orderEntities =  daWorkOrderDao.getWorkOrder(request);
//             if (!CollectionUtils.isEmpty(orderEntities)){
//                 for (DaWorkOrderEntity orderEntity : orderEntities){
//                     ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
//                     BeanUtils.copyProperties(request,chatRecordMqMsg);
//                     chatRecordMqMsg.setWorkOrderId(orderEntity.getId());
//                     chatRecordMqMsg.setEventId(DockingConstant.FINISH_EVENT);
//                     //已生成工单，发送工单完成事件
//                     mqMessageHandler.sendMsg(privateChatTopic, null, chatRecordMqMsg);
//                     log.info("患者私聊，发送记录生成消息tag=[{}]，验证通过，患者信息=[{}]",privateChatTopic, chatRecordMqMsg);
//                 }
//             }else {
                 ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
                 BeanUtils.copyProperties(request,chatRecordMqMsg);
                 chatRecordMqMsg.setWorkOrderId(entity.getWorkOrderId());
                 chatRecordMqMsg.setEventId(DockingConstant.FINISH_EVENT);
                 //已生成工单，发送工单完成事件
                 mqMessageHandler.sendMsg(privateChatTopic, null, chatRecordMqMsg);
                 log.info("患者私聊，发送记录生成消息tag=[{}]，验证通过，患者信息=[{}]",privateChatTopic, chatRecordMqMsg);
//             }
        }
        //始终更新记录数据
        Boolean updateRecord =  updateRecord(request);
        log.info("患者回复数据, 作废记录数据完成：{}",updateRecord);
        return Result.success();
    }

    private Boolean updateRecord(ChatEventRequest request){
        DaWorkChatRelationEntity relationEntity = new DaWorkChatRelationEntity();
        relationEntity.setGroupId(request.getAssistantPatientGroupId());
        relationEntity.setDelFlag(DaWorkChatRelationEntity.invalid_static);
        return relationDao.updateByGroupId(relationEntity);
    }

    public DaWorkChatRelationEntity getChatRecord(ChatEventRequest request){
        Wrapper<DaWorkChatRelationEntity> entityWrapper = Wrappers.<DaWorkChatRelationEntity>lambdaQuery()
                .eq(DaWorkChatRelationEntity::getGroupId,request.getAssistantPatientGroupId())
                .eq(DaWorkChatRelationEntity::getDelFlag,DaWorkChatRelationEntity.valid_static)
                .ne(DaWorkChatRelationEntity::getWorkOrderId, 0l)
                .orderByDesc(DaWorkChatRelationEntity::getId);
        List<DaWorkChatRelationEntity> entities = relationDao.selectList(entityWrapper);
        if (!CollectionUtils.isEmpty(entities)){
            return entities.get(0);
        }
        return null;
    }
}
