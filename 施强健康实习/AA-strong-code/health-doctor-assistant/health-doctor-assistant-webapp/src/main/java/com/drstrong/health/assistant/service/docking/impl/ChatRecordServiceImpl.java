package com.drstrong.health.assistant.service.docking.impl;

import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.DaWorkChatRelationDao;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.docking.ChatRecordService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatRecordServiceImpl implements ChatRecordService {
    @Value("${docking.createWorkOrder.timeout}")
    private Long timeout;
    // 创建工单过滤失效
    @Value("${docking.chatRecord.invalid.timeout}")
    private Long invalidTimeOut;
    //Completed 已完成
    @Value("${docking.chatRecord.Completed.timeout}")
    private Long completedTimeout;
    @Value("${rocketmq.doctor.assistant.docking.event.topic}")
    private String privateChatTopic;
    @Resource
    private DaWorkChatRelationDao relationDao;
    @Resource
    private DaWorkChatRelationDao daWorkChatRelationDao;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    MqMessageHandler mqMessageHandler;

    @Override
    public void createWorkOrder() {
        List<DaWorkChatRelationEntity> relationEntities = daWorkChatRelationDao.getBeWorkOrder(timeout,invalidTimeOut);
        if (CollectionUtils.isEmpty(relationEntities)){
            return;
        }
        log.info("满足15分钟内生成工单数据工单：{}",relationEntities);
        Map<String,List<DaWorkChatRelationEntity>> relationEntitieMap = relationEntities.stream().collect(Collectors.groupingBy(DaWorkChatRelationEntity::getGroupId));
        List<DaWorkChatRelationEntity> updateList = new ArrayList<>();
        for (String groupId : relationEntitieMap.keySet()) {
            boolean hasCreateOrder = false;
            List<DaWorkChatRelationEntity> daWorkChatRelationEntityList = relationEntitieMap.get(groupId);
            for (DaWorkChatRelationEntity entity : daWorkChatRelationEntityList) {
                if(hasCreateOrder){
                    updateList.add(entity);
                    continue;
                }
                //存在6小时内生成的待处理工单 不新生成会话
                Integer isPending = relationDao.getPendingWorkOrder(entity.getUcPatientId(),entity.getGroupId());
                if (isPending > 0){
                    updateList.add(entity);
                    continue;
                }
                //存在半小时内生成的已完成工单
                Integer isCompleted = relationDao.getCompletedWorkOrder(entity.getUcPatientId(),entity.getGroupId(),completedTimeout);
                if (isCompleted > 0){
                    updateList.add(entity);
                    continue;
                }
                ChatRecordMqMsg chatRecordMqMsg = assembleMsg(entity);
                if (chatRecordMqMsg != null){
                    mqMessageHandler.sendMsg(privateChatTopic,null,chatRecordMqMsg);
                    log.info("私聊记录未回复数据,生成工单事件,topic：{},msg:{}",privateChatTopic,chatRecordMqMsg);
                    hasCreateOrder = true;
                }
            }
        }
        updateEntityList(updateList);
    }

    private void updateEntityList(List<DaWorkChatRelationEntity> updateList){
        log.info("作废无效工单工单数据工单：{}",updateList);
        List<Long> entityIds = updateList.stream().map(DaWorkChatRelationEntity::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(entityIds)){
            relationDao.updateBatch(entityIds);
        }
    }

    private ChatRecordMqMsg assembleMsg(DaWorkChatRelationEntity entity){
        ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
        chatRecordMqMsg.setEventId(DockingConstant.CREATE_PRIVATE_CHAT_EVENT);
        chatRecordMqMsg.setUcPatientId(entity.getUcPatientId());
        chatRecordMqMsg.setMsgId(entity.getMsgId());
        chatRecordMqMsg.setAssistantPatientGroupId(entity.getGroupId());
        chatRecordMqMsg.setUserType(DockingConstant.USER_PATIENT);
        chatRecordMqMsg.setCreatedAt(DateUtils.formatDate(new Date(),"yyyy-MM-dd hh:mm:ss"));
        CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(entity.getGroupId());
        if (response.isSuccess() && response.getData() != null){
            Long ucDoctorId = Long.valueOf(response.getData().getGroupBusinessId());
             if (ucDoctorId == null) {
                return null;
            }
            chatRecordMqMsg.setUcDoctorId(ucDoctorId);
            Result<BsUserInfoVO> result = ucUserFacade.selectBDByDoctorId(ucDoctorId);
            if (result.isSuccess() && result.getData() != null){
                chatRecordMqMsg.setUcBDId(result.getData().getUcUserId());
                chatRecordMqMsg.setErpId(result.getData().getErpId());
            }
        }
        return chatRecordMqMsg;
    }

}
