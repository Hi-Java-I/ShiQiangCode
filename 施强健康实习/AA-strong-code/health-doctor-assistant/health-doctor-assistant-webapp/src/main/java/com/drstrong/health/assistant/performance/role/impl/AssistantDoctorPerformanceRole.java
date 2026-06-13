package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class AssistantDoctorPerformanceRole extends BasePerformanceRole {
    @Resource
    private ImFeignPro imFeignPro;

    @Value("${ChatRecordPerformanceRole.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        log.info("AssistantDoctorPerformanceRole[]reachGoal[]workCompleteMsg:{} info:{}", workCompleteMsg, info);
        ImChatRecordRequest request = new ImChatRecordRequest();
        request.setStartTime(workCompleteMsg.getDealTime().getTime());
        request.setEndTime(workCompleteMsg.getCompleteTime().getTime());
        request.setUserType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        String assistantDoctorGroupId = info.getAssistantDoctorGroupId();
        if (StringUtils.isBlank(assistantDoctorGroupId)) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            assistantDoctorGroupId = groupInfo.getDoctorGroupId();
        }
        request.setNotMsgTypeList(notMsgTypeList);
        request.setMsgTypeList(null);
        request.setUcUserId(null);
        request.setGroupIds(Stream.of(assistantDoctorGroupId).filter(Objects::nonNull).collect(Collectors.toList()));
        List<ChatRecordDTO> chatRecordList = imFeignPro.whetherUsersChatInGroupsInfosV2(request);
        log.info("AssistantDoctorPerformanceRole[]reachGoal[]chatRecordDTOS:{}", chatRecordList);
        super.saveLog(workCompleteMsg, info, chatRecordList);
        chatRecordList = chatRecordList.stream().filter(i -> !Objects.equals(i.getMsgStatus(), -1)).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(chatRecordList);
    }
}
