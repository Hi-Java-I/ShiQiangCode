package com.drstrong.health.assistant.strategy.privateChat.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.DaGenerateOrderWhiteListDao;
import com.drstrong.health.assistant.dao.DaWorkChatRelationDao;
import com.drstrong.health.assistant.entity.DaGenerateOrderWhiteListEntity;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.strategy.privateChat.IPrivateChatStrategy;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component("ChatRecordEvent")
public class ChatRecordEvent implements IPrivateChatStrategy {
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    //No reply 未回复
    @Value("${docking.chatRecord.NoReply.timeout}")
    private Long noReplyTimeout;
    @Value("${bd.white.list.switch}")
    private Boolean bdSwitch;
    @Resource
    private DaWorkChatRelationDao relationDao;
    @Resource
    private ImServiceApi imServiceApi;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Resource
    private DaGenerateOrderWhiteListDao daGenerateOrderWhiteListDao;
    @Override
    public Result<Void> generateEvent(ChatEventRequest request) {
        //根据 找对应的医生-- 可以通过群组找 对应的bd 校验bd在群里
        if (!checkBDWhite(request)){
            return Result.success();
        }
        //有没有发送15分钟内未回复患者数据
        Boolean groupExist = redisTemplate.hasKey(request.getAssistantPatientGroupId());
        log.info("通过群组查询是否有{}分钟内未回复患者数据:{},{}",noReplyTimeout,request.getAssistantPatientGroupId(),groupExist);
        if (groupExist){//存在数据，患者其他消息无需处理
            return Result.success();
        }
        //新群组，新增缓存
        redisTemplate.opsForValue().set(request.getAssistantPatientGroupId(), request.getAssistantPatientGroupId()+"_"+request.getUcPatientId(),
                noReplyTimeout, TimeUnit.MINUTES);
        //新增记录数据
        saveRecord(request);
        return  Result.success();
    }

    private Boolean checkBDWhite(ChatEventRequest request){
        if(null != bdSwitch && bdSwitch){
            log.info("不需要白名单");
            return Boolean.TRUE;
        }
        CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(request.getAssistantPatientGroupId());
        if (response.isSuccess() && response.getData() != null){
            Long ucDoctorId = Long.valueOf(response.getData().getGroupBusinessId());
            if (ucDoctorId == null) {
                return false;
            }
            Result<BsUserInfoVO> result = ucUserFacade.selectBDByDoctorId(ucDoctorId);
            if (result.isSuccess() && result.getData() != null){
                 //确认bd是否在白名单中存在，ture 代表有数据
                Boolean checkWhite =  checkDoctorWhiteList(result.getData().getUcUserId());
                log.info("患者私聊 对应医生：{} 绑定bd：{}是否在白名单内:{}",ucDoctorId,result.getData(),checkWhite);
               return checkWhite;
            }
        }
        return false;
    }
    public Boolean checkDoctorWhiteList(Long ucBDId) {
        // 筛选白名单，考虑上线后的数据量及初次上线可能存在的不稳定因素，上线后，会先采取圈定小范围BD
        Wrapper<DaGenerateOrderWhiteListEntity> whiteListQuaryWrapper = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaUpdate()
                .eq(DaGenerateOrderWhiteListEntity::getDoctorId, ucBDId)
                .eq(DaGenerateOrderWhiteListEntity::getWorkOrderType, DockingConstant.USER_SALE);
        return daGenerateOrderWhiteListDao.selectCount(whiteListQuaryWrapper) > 0;
    }
    private void saveRecord(ChatEventRequest request){
        DaWorkChatRelationEntity relationEntity = new DaWorkChatRelationEntity();
        relationEntity.setUcPatientId(request.getUcPatientId());
        relationEntity.setGroupId(request.getAssistantPatientGroupId());
        relationEntity.setMsgId(request.getMsgId());
        relationDao.insert(relationEntity);
        log.info("保存患者记录数据成功：{}",relationEntity);
    }
}
