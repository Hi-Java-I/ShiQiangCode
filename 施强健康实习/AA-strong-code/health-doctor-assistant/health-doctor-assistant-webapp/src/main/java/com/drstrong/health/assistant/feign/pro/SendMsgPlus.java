package com.drstrong.health.assistant.feign.pro;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName SendMsgPlus
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/30 14:46
 */
@Component
@Slf4j
public class SendMsgPlus {
    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImServiceApi imServiceApi;

    @Value("${doctor.assistant.require.follow.send.signFor.msg.not.disturb.start.hour:21}")
    private Integer requireFollowNotdisturbStartHour;

    @Value("${doctor.assistant.require.follow.send.signFor.msg.not.disturb.start.minutes:30}")
    private Integer requireFollowNotdisturbStartMinutes;

    @Value("${doctor.assistant.require.follow.send.signFor.msg.not.disturb.end.hour:8}")
    private Integer requireFollowNotdisturbEndHour;

    @Value("${doctor.assistant.require.follow.send.signFor.msg.not.disturb.end.minutes:0}")
    private Integer requireFollowNotdisturbEndMinutes;

    @Value("${doctor.assistant.require.follow.send.signFor.monitoring.seconds:10800}")
    private Long requireFollowMonitoringSeconds;

    @Value("${doctor.assistant.require.follow.send.signFor.interval.days:1}")
    private Integer requireFollowIntervalDays;

    @Value("${request.url.priefix}")
    private String requestUrlPriefix;

    /**
     * @Description 通用方法
     * @Date 2024/11/30
     * @param adminMsgSendMonitoringDTO
    **/
    public void sendDelayMsgByAdmin(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO) {
        try {
            log.info("以管理员身份给群聊发送延迟消息adminMsgSendMonitoringDTO:{}", adminMsgSendMonitoringDTO);
            CommonResponse<Void> response = imServiceApi.sendDelayMsgByAdmin(adminMsgSendMonitoringDTO);
            log.info("以管理员身份给群聊发送延迟消息response:{}", response);
            if (!response.isSuccess()) {
                log.error("以管理员身份给群聊发送延迟消息异常:{}", response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:sendDelayMsgByAdmin]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * @Description 需求跟踪发放消息
     * @Date 2024/11/30
     * @param adminMsgSendMonitoringDTO
     **/
    public void sendDelayMsgByAdminForRequireFollow(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO) {
        try {
            adminMsgSendMonitoringDTO.setNotdisturbFlag(Boolean.TRUE);
            adminMsgSendMonitoringDTO.setNotdisturbStartHour(requireFollowNotdisturbStartHour);
            adminMsgSendMonitoringDTO.setNotdisturbStartMinutes(requireFollowNotdisturbStartMinutes);
            adminMsgSendMonitoringDTO.setNotdisturbEndHour(requireFollowNotdisturbEndHour);
            adminMsgSendMonitoringDTO.setNotdisturbEndMinutes(requireFollowNotdisturbEndMinutes);
            adminMsgSendMonitoringDTO.setMonitoringSeconds(requireFollowMonitoringSeconds);
            adminMsgSendMonitoringDTO.setIntervalDays(requireFollowIntervalDays);
            adminMsgSendMonitoringDTO.setCallBackUrl(requestUrlPriefix + ServiceNameConstants.DOCTOR_ASSISTANT + "/inner/doctor-assistant/requireFollowSendMsgCallback");

            log.info("以管理员身份给群聊发送延迟消息adminMsgSendMonitoringDTO:{}", adminMsgSendMonitoringDTO);
            CommonResponse<Void> response = imServiceApi.sendDelayMsgByAdmin(adminMsgSendMonitoringDTO);
            log.info("以管理员身份给群聊发送延迟消息response:{}", response);
            if (!response.isSuccess()) {
                log.error("以管理员身份给群聊发送延迟消息异常:{}", response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:sendDelayMsgByAdmin]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
