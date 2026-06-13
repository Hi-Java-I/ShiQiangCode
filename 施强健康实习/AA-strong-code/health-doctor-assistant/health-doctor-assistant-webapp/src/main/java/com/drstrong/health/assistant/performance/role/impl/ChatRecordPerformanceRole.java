package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.assistant.performance.role.IPerformanceRole;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * IM聊天记录
 */
@Component
@Slf4j
public class ChatRecordPerformanceRole extends BasePerformanceRole implements IPerformanceRole {


    @Value("${ChatRecordPerformanceRole.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;
    @Resource
    private ImFeignPro imFeignPro;


    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return this.reachGoalWithUserTypeAndUserId(workCompleteMsg, info,AccountTypeEnum.DOCTOR_ASSISTANT.getValue(),null);
    }


    public boolean reachGoalWithUserTypeAndUserId(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Integer userType,Long ucId) {
        // 查询聊天记录数据
        List<ChatRecordDTO> chatRecordDTOS = getChatHistoryByWorkOrderBetween(workCompleteMsg, info, null, userType, ucId);
        // 插入记录数据
        super.saveLog(workCompleteMsg, info, chatRecordDTOS);
        chatRecordDTOS = chatRecordDTOS.stream().filter(i -> !Objects.equals(i.getMsgStatus(), -1)).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(chatRecordDTOS);
    }


    public List<ChatRecordDTO> getChatHistoryByWorkOrderBetween(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, List<Integer> mesTypeList, Integer userType, Long ucId) {
        ImChatRecordRequest request = new ImChatRecordRequest();
        request.setStartTime(workCompleteMsg.getDealTime().getTime());
        request.setEndTime(workCompleteMsg.getCompleteTime().getTime());
        request.setUserType(userType);
        String privateGroupId = info.getAssistantPatientGroupId();
        String doctorPatientGroupId = info.getDoctorPatientGroupId();
        if (StringUtils.isBlank(privateGroupId) || StringUtils.isBlank(doctorPatientGroupId)) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            privateGroupId = groupInfo.getPrivateGroupId();
            doctorPatientGroupId = groupInfo.getGroupId();
        }
        request.setNotMsgTypeList(notMsgTypeList);
        request.setMsgTypeList(mesTypeList);
        request.setUcUserId(ucId);
        request.setGroupIds(Stream.of(privateGroupId, doctorPatientGroupId, info.getGuideConsultGroupId()).filter(Objects::nonNull).collect(Collectors.toList()));
        return imFeignPro.whetherUsersChatInGroupsInfosV2(request);
    }

}
