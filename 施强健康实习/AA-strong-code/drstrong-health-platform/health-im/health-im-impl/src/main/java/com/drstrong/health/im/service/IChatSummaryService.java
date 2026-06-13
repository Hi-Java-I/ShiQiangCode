package com.drstrong.health.im.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.drstrong.health.imapi.domain.vo.UpdateChatSummaryImageVO;

import java.util.List;

public interface IChatSummaryService {
    String createChatSummary(CreateChatSummaryVO createDTO);

    void pushChatSummary(String chatSummaryId, String doctorPatientGroupId, Long workOrderId, String doctorAssistantName, Integer userType, Long ucId);

    ChatSummaryInfoVO getChatSummary(String chatSummaryId);

    List<ChatRecordDTO>  getChatRecordDTOByMsgId(List<Long> msgList, String groupId);

    ChatSummary getById(String chatSummaryId);

    void updateChatSummary(ChatSummaryUpdateVO updateDTO, String groupId);

    PageResult<ChatSummaryInfoVO> pageChatSummary(int pageSize, int currPage);

    List<ChatRecordDTO> getChatRecord(String chatSummaryId);

    PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId);

    List<ChatSummaryInfoVO> getChatSummaryByWorkOrderId(Long workOrderId);

    void updateChatSummaryImage(UpdateChatSummaryImageVO updateChatSummarVO);

    void updateWorkOrderIds(ChatSummaryUpdateVO chatSummaryUpdateVO);

    /**
     * 推送AI导诊咨询聊天小结到三方群
     *
     * @param createDTO
     */
    void pushAiGuideConsultChatSummary(CreateChatSummaryVO createDTO);

}
