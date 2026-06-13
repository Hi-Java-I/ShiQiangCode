package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.datasync.mq.model.MaxwellMqBaseMode;
import com.drstrong.health.eventcenter.maxwel.dto.WorkOrderInfoDTO;
import com.drstrong.health.eventcenter.mq.consumer.BaseKafkaConsumer;
import com.drstrong.health.eventcenter.services.MqMessageHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class WorkOrderChangeConsumer extends BaseKafkaConsumer {

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${doctor.assistant.work.order.finish.topic}")
    private String workOrderEventTopic;

    @Value("${doctor.assistant.work.order.finish.delayLevel:3}")
    private Integer delayLevel;

    @Value("${kafka.env:5}")
    private String env;

    @KafkaListener(topics = "${kafka_topic_workorder_change}", groupId = "${kafka_group_workorder_change}")
    public void processMessage(ConsumerRecord<?, ?> record, Acknowledgment ack) {
        try {
            String message = maxwellKafkaMessageDataCheck(record);
            if (message == null) {
                log.warn("Message validation failed. Acknowledging record to avoid reprocessing.");
                ack.acknowledge();
                return;
            }
            log.info("Processed message: {}", message);
            MaxwellMqBaseMode maxwellMqBaseMode = JSONUtil.toBean(message, MaxwellMqBaseMode.class);
            // 只今天UPDATE语句（Maxwell自身应该先配置正确）
            if (!Objects.equals(StringUtils.toRootLowerCase(maxwellMqBaseMode.getType()),"update")){
                log.warn("当前接受到非Update语句，请检查Maxwell配置是否正确");
                return;
            }
            // 转换成业务数据（Maxwell自身应该先配置正确）
            List<WorkOrderInfoDTO> workOrderInfoDTOS = convertList(maxwellMqBaseMode.getData());
            // 开始处理业务
            // 过滤非施强健康的业务
            workOrderInfoDTOS = checkHealthData(workOrderInfoDTOS);
            if (CollectionUtil.isEmpty(workOrderInfoDTOS)){
                ack.acknowledge();
                log.info("没有属于施强健康的数据");
                return;
            }
            //转换并发送延迟MQ
            List<WorkCompleteMsg> workCompleteMsgList = convertToWorkCompleteMsg(workOrderInfoDTOS);
            List<WorkOrderInfoDTO> olds = convertList(maxwellMqBaseMode.getOld());
            sendRocketMq(workCompleteMsgList,olds);
            ack.acknowledge();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error processing message from Kafka: ", e);
            throw new BusinessException("kafka 消息转换错误");
        }
    }


    public static List<WorkOrderInfoDTO> convertList(List<Map<String, Object>> maps) {
        return objectMapper.convertValue(maps, new TypeReference<List<WorkOrderInfoDTO>>() {});
    }




    private List<WorkOrderInfoDTO> checkHealthData(List<WorkOrderInfoDTO> dtos){
        if (CollectionUtil.isEmpty(dtos)){
            return new ArrayList<>();
        }
        // 注意！！！这里不引入中台的包 source 1：系统工单 2：个人工单  tenantId 1:施强健康
        return dtos.stream().filter(i-> Arrays.asList(1,2).contains(i.getSource()) && Objects.equals(i.getTenantId(),1)).collect(Collectors.toList());
    }

    public static List<WorkCompleteMsg> convertToWorkCompleteMsg(List<WorkOrderInfoDTO> dtos){
        List<WorkCompleteMsg> workCompleteMsgList = new ArrayList<>();
        dtos.forEach(i->{workCompleteMsgList.add(convertToWorkCompleteMsg(i));});
        return workCompleteMsgList;
    }



    public static WorkCompleteMsg convertToWorkCompleteMsg(WorkOrderInfoDTO dto) {
        if (dto == null) {
            return null;
        }
        WorkCompleteMsg msg = new WorkCompleteMsg();
        msg.setId(dto.getId());
        msg.setTitle(dto.getTitle());
        msg.setType(dto.getType());
        msg.setPriority(dto.getPriority());
        msg.setSource(dto.getSource());
        msg.setState(dto.getState());
        msg.setParentId(dto.getParentId());
        msg.setBusinessType(dto.getBusinessType());
        msg.setRemark(dto.getRemark());
        msg.setBelongUserId(dto.getBelongUserId());
        msg.setCompleteUserId(dto.getCompleteUserId());
        msg.setStartTime(dto.getStartTime());
        msg.setTimeoutTime(dto.getTimeoutTime());
        msg.setCompleteTime(dto.getCompleteTime());
        msg.setDealTime(dto.getDealTime());
        msg.setDuration(dto.getDuration());
        msg.setExtraInfo(dto.getExtraInfo() != null ? JSON.toJSONString(dto.getExtraInfo()) : null);
        msg.setCreatedOn(dto.getCreatedOn());
        msg.setCreatedBy(dto.getCreatedBy());
        msg.setModifiedOn(dto.getModifiedOn());
        msg.setModifiedBy(dto.getModifiedBy());
        msg.setIsDeleted(dto.getIsDeleted() != null && dto.getIsDeleted().equals(1));
        msg.setTenantId(dto.getTenantId());
        msg.setMqSource(WorkCompleteMsg.MQ_SOURCE_MAXWELL);
        msg.setSubState(dto.getSubState() != null ? dto.getSubState().toString() : null);
        return msg;
    }


    /**
     * 注意
     * Maxwell old字段信息不全,中能从数组中提取第一个这样匹配。
     * 经过多次实验，old字段每次只会返回一个
     * @param workCompleteMsgList
     * @param olds
     */
    private void sendRocketMq(List<WorkCompleteMsg> workCompleteMsgList,List<WorkOrderInfoDTO> olds){
        if (CollectionUtil.isEmpty(workCompleteMsgList)){
            log.info("没有要发送的MQ");
            return;
        }
        for (WorkCompleteMsg mqMsg : workCompleteMsgList) {
            if (CollectionUtil.isEmpty(olds)){
                log.warn("当前工单获取old数据失败");
                continue;
            }
            // 判断是不是从处理中变成已完成
            WorkOrderInfoDTO old = olds.get(0);
            if (Objects.isNull(old) || old.getState() != WorkOrderConstant.DOING || mqMsg.getState() !=WorkOrderConstant.FINISHED){
                log.warn("当前工单变更前状态非 处理中,或变更后状态非已完成");
                continue;
            }
            mqMsg.setTargetEnv(env);
            mqMsg.setEnv(env);
            mqMessageHandler.sendDelyMsg(workOrderEventTopic, "", delayLevel, mqMsg);
        }
    }

}
