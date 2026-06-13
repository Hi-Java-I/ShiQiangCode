package com.drstrong.health.im.mq.service.Impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.im.domain.entity.ImGroupOperateRecord;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.enums.MsgReadBussinessTypeEnum;
import com.drstrong.health.im.feign.DoctorAssistantFeignClient;
import com.drstrong.health.im.mq.service.ImMqService;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.*;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Service
public class ImMqServiceImpl implements ImMqService {

    @Resource
    IChatSummaryLogService chatSummaryLogService;

    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

    @Autowired
    IImGroupOperateRecordService iImGroupOperateRecordService;

    @Autowired
    IMessageService iMessageService;

    @Autowired
    ImGroupMongoService imGroupMongoService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    @Resource
    private IChatReadRecordService readRecordService;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Resource
    IChatRecordMongoService chatRecordMongoService;

    @Value("${consumer.private-chat.audit-Read.doctor.topic}")
    String topic;

    @Value("${consumer.private-chat.audit-Read.doctor.tag}")
     String tag;
    private static final String SPLIT = StrUtil.AT;

    @Override
    public void addChatSummary(AddChatSummaryLogMqMsg message) {
        log.info("start consume AddChatSummaryLogMqMsg:[{}]", message);
        if (null == message) {
            log.error("AddChatSummaryLogMqMsg is null");
            return;
        }
        chatSummaryLogService.saveChatSummaryLog(message);
    }

    @Override
    public void groupNotice24hNotHandle(NoticeMqMsg message) {
        log.info("start consume admin-24h-no-handle-notice, NoticeMqMsg:[{}]", message);
        if (message == null) {
            log.error("admin-24h-no-handle-notice:noticeMqMsg is null");
            return;
        }
        Long operateRecordId = message.getOperateRecordId();
        if (operateRecordId == null) {
            log.error("admin-24h-no-handle-notice:operateRecordId is null");
            return;
        }

        ImGroupOperateRecord operateRecord = iImGroupOperateRecordService.getById(operateRecordId);
        if (operateRecord == null) {
            log.error("admin-24h-no-handle-notice:operateRecord is null");
            return;
        }
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getOperateRecordId, operateRecordId)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED)
                .select(ImGroupNotice::getId, ImGroupNotice::getToUcId);

        List<ImGroupNotice> groupNotices = iImGroupNoticeService.list(queryWrapper);
        if (CollectionUtils.isEmpty(groupNotices)) {
            log.info("admin-24h-no-handle-notice：该操作记录:[{}]没有待处理的通知", operateRecordId);
            return;
        }

        int size = groupNotices.size();
        log.info("admin-24h-no-handle-notice：该操作记录:[{}]发现:[{}]个待处理的通知", operateRecordId, size);
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TIMEOUT)
                .eq(ImGroupNotice::getOperateRecordId, operateRecordId)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED);
        boolean update = iImGroupNoticeService.update(updateWrapper);
        if (update) {
            log.info("admin-24h-no-handle-notice：已将操作记录为：[{}]对应的待处理的通知的状态更新为【超时】", operateRecordId);
        } else {
            log.warn("admin-24h-no-handle-notice：更新操作记录为：[{}]对应的待处理的通知的状态时，未成功", operateRecordId);
        }
    }

    @Override
    public void batchSendMessage(BatchSendMessage message) {
    }

    @Override
    public void sendDelayMsg(ImMsgDelaySendMqMsg imMsgDelaySendMqMsg) {
        messageService.sendSignForTipMsg(imMsgDelaySendMqMsg);
    }

    @Override
    public void hasReadOrSendAgain(AuditReadMsg message) {
        Assert.notNull(message,"message不可为空");
        Assert.notNull(message.getGroupId(),"GroupId不可为空");
        Assert.notNull(message.getMessageId(),"MessageId不可为空");
        Assert.notNull(message.getUcUserId(),"UcUserId不可为空");
        Assert.notNull(message.getIdentityType(),"IdentityType不可为空");
        Assert.notNull(message.getImSendUnread(),"ImSendUnread不可为空");
        if(message.getType().equals(1)){
            String key = MsgReadBussinessTypeEnum.SIGNDOCTOR_WORKORDER_COMPLETE.getBusinessValue() + SPLIT +
                    message.getUcUserId()+SPLIT+ message.getMsgId();
            //判断是否已读,若未读：再次发送MQ消息并发送话术2
            Boolean hasread = readRecordService.checkMsgRead(Long.valueOf(message.getMsgId()),
                    message.getUcUserId(), message.getIdentityType());
            if(hasread){
                log.info("医生已读第一条话术，无需推送第二条话术");
                return;
            }
            String value=JSON.toJSONString(message);
            //消费幂等性判断
            if(redisTemplate.hasKey(key)){
                log.info("消息重复消费");
                return;
            }
            redisTemplate.opsForValue().set(key, value);
            messageService.sendTextMessageToGroupWithGroupIdByAdmin(message.getGroupId(), message.getImSendUnread());
            message.setType(2);
            message.setMessageId(UUID.randomUUID().toString());
            mqMessageHandler.sendSelfDefineDelayMsg(topic, tag,message.getImSendUnreadTime(),message);
            log.info("医生未读第一条话术，推送第二条话术");

        }else if(message.getType().equals(2)){
            //创建工单
            Boolean hasread = readRecordService.checkMsgRead(Long.valueOf(message.getMsgId()),
                    message.getUcUserId(), message.getIdentityType());
            if(hasread) {
                log.info("医生已读第一条话术  无需创建健管工单");
                return;
            }
            log.info("医生话术未读，开始创建健管工单");
            CreateDoctorRegisterOrderRequest request=new CreateDoctorRegisterOrderRequest();
            request.setDoctorId(message.getDoctorId());
            request.setDoctorName(message.getDoctorName());
            request.setDoctorUserId(message.getUcUserId());
            request.setMessageGroupId(message.getGroupId());
            Result result = doctorAssistantFeignClient.sendWorkOrderToAssistant(request);
            log.info("创建工单状态"+result.getCode()+result.getMsg());
        }
    }

    @Override
    public void monitoringGroupMsg(MonitoringGroupMqMsg message) {
        messageService.monitoringGroupMsg(message.getAdminMsgSendMonitoringDTO(), LocalDateTime.now(), message.getGroupIdList());
    }

    /**
     * 修改处方im待审核消息中的购买状态或作废状态
     *
     * @param updateRecommendInfoMsg
     * @author liuqiuyi
     * @date 2025/8/23 11:18
     */
    @Override
    public void updateWaitAuditRecommendMsgInfo(UpdateRecommendInfoMsg updateRecommendInfoMsg) {
        // 1.获取医患群聊id
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(updateRecommendInfoMsg.getUcDoctorId(), String.valueOf(updateRecommendInfoMsg.getUcPatientId()), Constant.GROUP_TYPE.DOCTOR_TO_PATIENT);
        if (Objects.isNull(group)) {
            log.error("未找到医患三方群聊，不处理，请求入参为：{}", JSONUtil.toJsonStr(updateRecommendInfoMsg));
            return;
        }
        // 2.更新处方实例待审核消息体状态字段
        chatRecordMongoService.updateWaitAuditRecommendMsg(group.getGroupId(), updateRecommendInfoMsg, MsgTypeEnum.PRESCRIPTION_INSTANCE_WAIT_AUDIT.getBusinessType());
        chatRecordMongoService.updateWaitAuditRecommendMsg(group.getGroupId(), updateRecommendInfoMsg, MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType());
        chatRecordMongoService.updateWaitAuditRecommendMsg(group.getGroupId(), updateRecommendInfoMsg, MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType());
    }
}
