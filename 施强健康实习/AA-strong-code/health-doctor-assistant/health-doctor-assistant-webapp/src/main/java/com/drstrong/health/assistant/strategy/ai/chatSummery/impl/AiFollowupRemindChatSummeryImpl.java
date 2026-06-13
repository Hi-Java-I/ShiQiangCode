package com.drstrong.health.assistant.strategy.ai.chatSummery.impl;

import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

/**
 * @ClassName AiPrescriptionChatSummeryImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 14:15
 */
@Slf4j
@Component("followupReminder_issuance_chatSummery")
public class AiFollowupRemindChatSummeryImpl implements IAiChatSummeryStrategy {
    @Resource
    private CureFeignPlus cureFeignPlus;
    @Resource
    private ImFeignPro imFeignPro;
    @Value("${new.followup.reminder.day:1}")
    private Integer newFollowupReminderDay;

    @Override
    public String createChatSummary(AiChatSummeryCreateReq req) {
        LocalDate localDate = LocalDate.now().plusDays(newFollowupReminderDay);
        List<CureReserveWorkOrderDTO> cureList = cureFeignPlus.getToConsultCureReservesByDoctorPatientAndDate(localDate, req.getUcDoctorId(), req.getUcPatientId());
        if (CollectionUtils.isEmpty(cureList)) {
            return Strings.EMPTY;
        }
        CureReserveWorkOrderDTO dto = cureList.get(0);

        CreateChatSummaryVO createChatSummaryVO = buildCreateChatSummaryVO(req.getChatSummaryContent(), req.getFinalPrivateGroupId(),
                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());

        createChatSummaryVO.setCureReserveId(dto.getCureReserveId());

        String chatSummaryId = imFeignPro.createAIChatSummary(createChatSummaryVO);
        return chatSummaryId;
    }

    private CreateChatSummaryVO buildCreateChatSummaryVO(String content, String groupId, Integer groupType) {
        CreateChatSummaryVO createChatSummaryVO = new CreateChatSummaryVO();
        createChatSummaryVO.setGroupId(groupId);
        createChatSummaryVO.setGroupType(groupType);
        createChatSummaryVO.setContents(content);
        createChatSummaryVO.setMsgIdList(Lists.newArrayList());
        createChatSummaryVO.setType(ChatSummaryTypeEnum.CHAT_FOLLOWUP_REMIND.getCode());
        return createChatSummaryVO;
    }
}
