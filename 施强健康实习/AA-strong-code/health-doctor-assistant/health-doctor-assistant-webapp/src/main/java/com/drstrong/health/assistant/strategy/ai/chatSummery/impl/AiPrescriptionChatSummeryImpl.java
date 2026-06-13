package com.drstrong.health.assistant.strategy.ai.chatSummery.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.common.enums.ChatSummaryTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;

/**
 * @ClassName AiPrescriptionChatSummeryImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/16 14:15
 */
@Slf4j
@Component("prescription_issuance_chatSummery")
public class AiPrescriptionChatSummeryImpl implements IAiChatSummeryStrategy {
    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Resource
    private ImFeignPro imFeignPro;

    @Override
    public String createChatSummary(AiChatSummeryCreateReq req) {
        List<String> parentSns = recomFeignPlus.getWaitBuyParentSnByUcDoctorIdAndUcPatientId(req.getUcPatientId(), req.getUcDoctorId());
        CreateChatSummaryVO createChatSummaryVO = buildCreateChatSummaryVO(req.getChatSummaryContent(), req.getFinalPrivateGroupId(),
                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());

        createChatSummaryVO.setParentSns(parentSns);

        String chatSummaryId = imFeignPro.createAIChatSummary(createChatSummaryVO);
        return chatSummaryId;
    }

    private CreateChatSummaryVO buildCreateChatSummaryVO(String content, String groupId, Integer groupType) {
        CreateChatSummaryVO createChatSummaryVO = new CreateChatSummaryVO();
        createChatSummaryVO.setGroupId(groupId);
        createChatSummaryVO.setGroupType(groupType);
        createChatSummaryVO.setContents(content);
        createChatSummaryVO.setMsgIdList(Lists.newArrayList());
        createChatSummaryVO.setType(ChatSummaryTypeEnum.PRESCRIPTION_WAIT_BUY.getCode());
        return createChatSummaryVO;
    }
}
