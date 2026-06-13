package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.assistant.feign.pro.ThirdPartyClientPlus;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.SystemAlarmProducer;
import com.drstrong.health.assistant.service.IHospitalFollowupService;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.HospitalFollowSendPartitionMqMsg;
import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupWorkOrderRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName HospitalFollowupServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 10:46
 */
@Service
@Slf4j
public class HospitalFollowupServiceImpl implements IHospitalFollowupService {

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value("${doctor.assistant.hospital.followup.create.key.minute:5}")
    private Integer hospitalFollowupTime;

    @Value("${doctor.assistant.hospital.followup.require.limit.minutes.size:500}")
    private Integer hospitalFollowupLimitSize;

    @Value("${doctor.assistant.hospital.followup.require.send.seconds:60}")
    private Integer hospitalFollowupSendSeconds;

    @Value("${rocketmq.doctor.assistant.hospital.followup.require.send.msg.topic}")
    private String hospitalFollowupMsgSendTopic;

    @Override
    public void createHospitalFollowupWorkOrderJob(LocalDateTime localDateTime, List<Long> ucPatientIds) {
        String redisKey = RedisKeyGenerator.getHospitalFollowupWorkOrderCreateLockKey(localDateTime.toString());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "createHospitalFollowupWorkOrderJob", hospitalFollowupTime, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("合作医院获取每日随访任务工单正在处理中:{}", localDateTime);
            return;
        }
        try {
            //1.获取需要生成的随访任务
            List<HospitalFollowupWorkOrderResponse> followupDetailList = getFollowupDetailList(localDateTime, ucPatientIds);
            if (CollectionUtils.isEmpty(followupDetailList)){
                log.info("合作医院获取每日随访任务工单无需处理localDateTime:{} ucPatientIds:{}",localDateTime,ucPatientIds);
                return;
            }

            //2.分组记录执行埋点数据
            sendHospitalFollowupMsg(followupDetailList);
        } catch (Exception e) {
            log.error("合作医院获取每日随访任务工单，执行当天的操作定时任务失败localDateTime：{} ucDoctorIds:{}", localDateTime, ucPatientIds,e);
            systemAlarmProducer.sendSystemAlarm("合作医院获取每日随访任务工单，执行当天的操作" + localDateTime + "定时任务失败", "", e.toString(), 0);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    private List<HospitalFollowupWorkOrderResponse> getFollowupDetailList(LocalDateTime localDateTime, List<Long> ucPatientIds){
        HospitalFollowupWorkOrderRequest request = new HospitalFollowupWorkOrderRequest();
        request.setLocalDateTime(localDateTime);
        request.setUcPatientIdList(ucPatientIds);
        return thirdPartyClientPlus.getPlanDetailListByPlannedExecutionTime(request);
    }

    private void sendHospitalFollowupMsg(List<HospitalFollowupWorkOrderResponse> sendMsgList){
        int totalSize = sendMsgList.size();
        int partitionCount = (int) Math.ceil((double) totalSize / hospitalFollowupLimitSize);

        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * hospitalFollowupLimitSize;
            int toIndex = Math.min(fromIndex + hospitalFollowupLimitSize, totalSize);
            List<HospitalFollowupWorkOrderResponse> partition = sendMsgList.subList(fromIndex, toIndex);
            // 处理分组后的数据
            processPartition(partition, i * hospitalFollowupSendSeconds, i);
        }
    }

    private void processPartition(List<HospitalFollowupWorkOrderResponse> partition, Integer delaySeconds, Integer sendPartitionNum){
        // 处理拆分后的每一份数据
        log.info("合作医院获取每日随访任务工单处理一份拆分数据，共 {} 条", partition.size());
        HospitalFollowSendPartitionMqMsg sendPartitionMqMsg = new HospitalFollowSendPartitionMqMsg();
        sendPartitionMqMsg.setSendMessageMqMsgList(BeanUtil.copyToList(partition, HospitalFollowupWorkOrderMsgResponse.class));
        sendPartitionMqMsg.setSendPartitionNum(sendPartitionNum);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(hospitalFollowupMsgSendTopic, null, delaySeconds, sendPartitionMqMsg);
    }
}
