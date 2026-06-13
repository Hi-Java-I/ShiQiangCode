package com.naiterui.ehp.bs.recommend.service.properties;

import cn.hutool.core.collection.CollUtil;
import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2025/07/30
 */
@Component
@Data
@Slf4j
public class PrescriptionWaitBuyAiAgentProperties {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 手机号:模板ID:医生医院:医生姓名
     */
    @Value("${patient.prescription.wait.buy.link:%s:%s:%s:%s:?p=6&source=%s&redirect=%s&doctorId=%s}")
    private String patientPrescriptionWaitBuyLink;

    /**
     * 手机号:模板ID:医生医院:医生姓名:复诊日期（复诊跟踪\复诊提醒）
     */
    @Value("${followup.task.sms.link:%s:%s:%s:%s:%s:?p=6&source=%s&redirect=%s&ucDoctorId=%s&groupId=%s&groupType=%s}")
    private String followupOrTaskSmsLink;

    /**
     * 手机号:模板ID:医生医院:医生姓名
     */
    @Value("${supplement.sms.link:%s:%s:%s:%s:?p=6&source=%s&redirect=%s&ucDoctorId=%s&groupId=%s&groupType=%s}")
    private String supplementSmsLink;

    /**
     * 手机号:模板ID:医生医院:医生姓名（复诊日期-未确认）
     */
    @Value("${followup.date.un.confirm.sms.link:%s:%s:%s:%s:?p=6&source=%s&redirect=%s&ucDoctorId=%s}")
    private String followupDateUnConfirmSmsLink;

    @ApolloJsonValue("${prescription.wait.buy.ai.agent.group_ids:['287611006550020']}")
    private Set<String> groupIds;

    @Value("${prescription.wait.buy.ai.agent.service.topic}")
    private String preWaitBuyAiAgentServiceTopic;

    @Value("${ai.agent.save.service.topic:topId_ai_save_agent}")
    private String aiAgentSaveServiceTopic;

    @Value("${prescription.wait.buy.ai.agent.service.first.delay.seconds:300}")
    private Long aiAgentServiceFirstDelaySeconds;

    @Value("${prescription.wait.buy.ai.agent.service.postpone.delay.seconds:1800}")
    private Long aiAgentServicePostponeDelaySeconds;

    @Value("${prescription.wait.buy.ai.agent.service.sms.delay.seconds:3600}")
    private Long aiAgentServiceSmsDelaySeconds;

    @Value("${prescription.wait.buy.ai.agent.service.terminate.delay.seconds:1800}")
    private Long aiAgentServiceTerminateDelaySeconds;

    @Value("${prescription.buy.terminate.agent.delay.seconds:300}")
    private Long prescriptionBuyTerminateAgentDelaySeconds;

    /**
     * 查询聊天记录，往前推的时间范围
     */
    @Value("${chat.scope.seconds:900}")
    private Integer chatScopeSeconds;

    /**
     * 免打扰开始时间 HH:mm格式
     */
    @Value("${not.disturb.start.time:22:00}")
    private String doNotDisturbStartTime;

    /**
     * 免打扰结束时间 HH:mm格式
     */
    @Value("${not.disturb.end.time:08:00}")
    private String doNotDisturbEndTime;

    /**
     * ai输入中显示时间配置
     */
    @Value("${ai.msg.in.put.show.seconds:10}")
    private Integer aiMsgInInputShowSeconds;

    @Value("${ai.cannot.reply.msg.content:暂不支持回复当前消息类型}")
    private String aiCannotReplyMsgContent;

    @Value("${ai.agent.global.switch:true}")
    private Boolean aiAgentGlobalSwitch;

    /**
     * 补充诊疗：场景注册扫码立马注册，主动服务1h后，查询前半小时是否有聊天
     * 确认复诊日期：预约单产生立马注册，主动服务1h后，查询前半小时是否有聊天
     * 复诊提醒：定时任务触发，查询前半小时是否有聊天
     * 复诊跟踪：定时任务触发，查询前半小时是否有聊天
     * 其他的都是对应场景立马注册，主动服务5分钟后，查询5分钟内是否有聊天
     */
    @Value("#{'${ai.chat.msg.time.by.scene.code.list:followupDateUnConfirm_issuance,followupTrack_issuance,followupReminder_issuance,supplementMedicalRecord_issuance}'.split(',')}")
    private List<String> chatMsgTimeBySceneCode;

    /**
     * 查询聊天记录，往前推的时间范围
     */
    @Value("${ai.chat.msg.time.scope.seconds:1800}")
    private Integer chatMsgTimeScopeSeconds;

    @Value("#{${ai.delay.chat.seconds.map:{'supplementMedicalRecord_issuance':3600,'followupDateUnConfirm_issuance':3600,'followupDateUnConfirm_issuance_buy':540,'prescription_issuance':300}}}")
    private Map<String, Long> delayAiChatSeconds;

    @Value("${ai.agent.common.buy.un.confirm.seconds:600}")
    private Long aiAgentCommonBuyUnConfirmSeconds;

    @Value("${ai.agent.common.buy.un.confirm.delay.seconds:30}")
    private Long aiAgentCommonBuyUnConfirmDelaySeconds;

    /**
     * 场景创建、主动服务开关，默认aiAgentNotCreate（默认场景，不存在，仅避免空值），存入既不服务
     */
    @Value("#{'${ai.agent.scene.not.create.list:aiAgentNotCreate}'.split(',')}")
    private List<String> aiAgentScentNotCreateList;

    /**
     * 私聊智能体被动回复开关，true为回复，false为不回复
     */
    @Value("${ai.agent.private.chat.switch:true}")
    private Boolean aiAgentPrivateChatSwitch;

    public Boolean checkGroupId(String groupId) {
        if (CollUtil.isEmpty(groupIds)) {
            return Boolean.TRUE;
        }
        return groupIds.contains(groupId);
    }

    public LocalTime getDisturbStartTime() {
        return LocalTime.parse(doNotDisturbStartTime, FORMATTER);
    }

    public LocalTime getDisturbEndTime() {
        return LocalTime.parse(doNotDisturbEndTime, FORMATTER);
    }
}
