package com.drstrong.health.assistant.strategy.ai.chatSummery.impl;

import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component("supplementRecord_issuance_chatSummery")
public class AiSupplementMedicalRecordChatSummeryImpl implements IAiChatSummeryStrategy {

    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Resource
    private ImFeignPro imFeignPro;

    @Override
    public String createChatSummary(AiChatSummeryCreateReq req) {
        CreateChatSummaryVO createChatSummaryVO = buildCreateChatSummaryVO(req.getChatSummaryContent(), req.getFinalPrivateGroupId(),
                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());


        String chatSummaryId = imFeignPro.createAIChatSummary(createChatSummaryVO);
        return chatSummaryId;
    }

    private CreateChatSummaryVO buildCreateChatSummaryVO(String content, String groupId, Integer groupType) {
        CreateChatSummaryVO createChatSummaryVO = new CreateChatSummaryVO();
        createChatSummaryVO.setGroupId(groupId);
        createChatSummaryVO.setGroupType(groupType);
        createChatSummaryVO.setContents(content);
        createChatSummaryVO.setMsgIdList(Lists.newArrayList());
        createChatSummaryVO.setType(ChatSummaryTypeEnum.CHAT_SUPPLEMENT_MEDICAL.getCode());
        return createChatSummaryVO;
    }
}
