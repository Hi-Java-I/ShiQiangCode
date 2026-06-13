package com.drstrong.health.assistant.strategy.ai.chatSummery.impl;

import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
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
import java.util.Objects;

/**
 * @ClassName AiFollowupDateUnConfirmChatSummeryImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 14:15
 */
@Slf4j
@Component("followupDateUnConfirm_issuance_chatSummery")
public class AiFollowupDateUnConfirmChatSummeryImpl implements IAiChatSummeryStrategy {
    @Resource
    private CureFeignPlus cureFeignPlus;
    @Resource
    private ImFeignPro imFeignPro;

    @Override
    public String createChatSummary(AiChatSummeryCreateReq req) {
        CureReserveInfoResponse cure = cureFeignPlus.selectCureRecently(req.getUcPatientId(),req.getUcDoctorId());
        if (Objects.isNull(cure)||Objects.isNull(cure.getReserveState())) {
            return Strings.EMPTY;
        }
        if (!Objects.equals(cure.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)){
            return Strings.EMPTY;
        }

        CreateChatSummaryVO createChatSummaryVO = buildCreateChatSummaryVO(req.getChatSummaryContent(), req.getFinalPrivateGroupId(),
                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());

        createChatSummaryVO.setCureReserveId(cure.getReserveId());

        String chatSummaryId = imFeignPro.createAIChatSummary(createChatSummaryVO);
        return chatSummaryId;
    }

    private CreateChatSummaryVO buildCreateChatSummaryVO(String content, String groupId, Integer groupType) {
        CreateChatSummaryVO createChatSummaryVO = new CreateChatSummaryVO();
        createChatSummaryVO.setGroupId(groupId);
        createChatSummaryVO.setGroupType(groupType);
        createChatSummaryVO.setContents(content);
        createChatSummaryVO.setMsgIdList(Lists.newArrayList());
        createChatSummaryVO.setType(ChatSummaryTypeEnum.CHAT_FOLLOWUP_DATE_DISAGREE.getCode());
        return createChatSummaryVO;
    }
}
