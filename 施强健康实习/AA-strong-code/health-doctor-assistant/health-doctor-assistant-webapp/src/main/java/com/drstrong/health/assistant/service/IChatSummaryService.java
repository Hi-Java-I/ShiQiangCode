package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.response.PatientDoctorInfoVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryLogVO;

import java.util.List;

public interface IChatSummaryService {

    ChatSummaryInfoVO getChatSummary(String chatSummaryId);

    PageResult<ChatSummaryInfoVO> pageChatSummary(int pageSize, int currPage);

    PageResult<ChatSummaryLogVO> pageChatSummaryLog(String chatSummaryId,int pageSize, int currPage);

    PatientDoctorInfoVO getDoctorPatientInfo(String groupId);

    PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId);

    PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId , Long patientProfileId);

    void buildChatSummaryForAiFollowupTask(String chatSummaryId);
}
