package com.naiterui.ehp.bs.patient.mq.handler;

import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * HealthLog的统一推送入口
 *
 * @author liuqiuyi
 * @date 2022/11/1 11:24
 */
@Slf4j
@Component
public class HealthLogMqHandler extends MqMessageHandler {

    /**
     * 患者点击关注公众号的事件
     */
    private static final String PATIENT_GET_ATTENTION_EVENT = "patient.get.attention.event";

    @Value("${health.log.topic}")
    private String logTopic;

    @Value("${health.log.tag}")
    private String logTag;

    /**
     * 发送 保存患者点击链接事件 操作日志
     *
     * @author liuqiuyi
     * @date 2022/11/1 11:53
     */
    public void sendSaveGetAttentionEvent(String requestSource, String jumpLink, Long userId) {
        log.info("发送患者点击关注公众号链接事件，业务场景为：{}，跳转的链接为：{},患者id为：{}", requestSource, jumpLink, userId);
        try {
            Map<String, String> contentMaps = new HashMap<>(4);
            contentMaps.put("requestSource", requestSource);
            contentMaps.put("jumpLink", jumpLink);
            contentMaps.put("operateId", userId.toString());

            HealthLog healthLog = HealthLog.builder()
                    .source(PATIENT_GET_ATTENTION_EVENT)
                    .tag(logTag)
                    .businessId(userId.toString())
                    .createdBy(userId.toString())
                    .createdById(userId.toString())
                    .uploaderType(OperateTypeEnum.PATIENT.getCode())
                    .createdAt(new Date())
                    .contentMaps(contentMaps)
                    .objectId(UUID.randomUUID().toString())
                    .build();
            String content = JSONUtil.toJsonStr(healthLog);

            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(content);
            baseMessage.setMessageId(IdWorker.get32UUID());

            super.sendMsg(logTopic, logTag, baseMessage);
        } catch (Throwable e) {
            log.error("发送患者点击关注公众号链接事件失败,异常信息为:", e);
        }
    }
}
