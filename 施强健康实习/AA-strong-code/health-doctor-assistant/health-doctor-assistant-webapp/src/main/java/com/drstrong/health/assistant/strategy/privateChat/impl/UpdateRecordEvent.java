package com.drstrong.health.assistant.strategy.privateChat.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.DaWorkChatRelationDao;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.strategy.privateChat.IPrivateChatStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @title
 * @date 2022/7/26/026 10:19
 * @author lilinqian
 * @description 工单创建完成后更新记录数据
 */
@Slf4j
@Component("UpdateRecordEvent")
public class UpdateRecordEvent implements IPrivateChatStrategy {

    @Resource
    private DaWorkChatRelationDao relationDao;

    @Override
    public Result<Void> generateEvent(ChatEventRequest request) {
        log.info("工单创建完成后更新记录数据回填工单 request:{} ",request );
        //根据数据，更新订单
        //查询该groupid的记录数据
        DaWorkChatRelationEntity entity = getChatRecord(request);
        if (entity != null){
            entity.setWorkOrderId(request.getWorkOrderId());
            entity.setOrderStatus(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT);
            //工单状态默认待分配  将工单id，更新
            int upRecord =  relationDao.updateById(entity);
            log.info("工单创建完成后更新记录数据成功 DaWorkChatRelationEntity:{},upRecord:{}",entity,upRecord);
        }
        return Result.success();
    }

    public DaWorkChatRelationEntity getChatRecord(ChatEventRequest request){
        Wrapper<DaWorkChatRelationEntity> entityWrapper = Wrappers.<DaWorkChatRelationEntity>lambdaQuery()
                .eq(DaWorkChatRelationEntity::getGroupId,request.getAssistantPatientGroupId())
                .eq(DaWorkChatRelationEntity::getDelFlag,DaWorkChatRelationEntity.valid_static)
                .orderByDesc(DaWorkChatRelationEntity::getId)
                .last("limit 1");
        return relationDao.selectOne(entityWrapper);
    }
}
