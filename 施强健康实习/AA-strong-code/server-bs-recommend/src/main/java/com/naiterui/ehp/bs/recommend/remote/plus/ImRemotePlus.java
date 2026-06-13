package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.ImPreAuditMsgDTO;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/15
 */
@Slf4j
@Component
public class ImRemotePlus {

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    public GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(Long owner, String groupBusinessId, Integer groupType) {
        try {
            return imGroupCommonApi.getGroupBaseInfoByBusinessInfo(owner, groupBusinessId, groupType);
        } catch (Exception e) {
            log.error("[IM服务调用异常:groupCommonApi-getGroupBaseInfoByBusinessInfo]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void updatePreAuditMsgByMsgId(ImPreAuditMsgDTO imPreAuditMsgDTO) {
        log.info("invoke ImChatRecordApi.updatePreAuditMsgByMsgId imPreAuditMsgDTO:{}", JSONObject.toJSONString(imPreAuditMsgDTO));
        try {
            CommonResponse<Void> voidCommonResponse = imChatRecordApi.updatePreAuditMsgByMsgId(imPreAuditMsgDTO);
            if (Objects.isNull(voidCommonResponse) || !voidCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImChatRecordApi.updatePreAuditMsgByMsgId error");
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.updatePreAuditMsgByMsgId error, e:", e);
        }
    }

    public MsgVO sendCmdMessage(CmdMessageDTO cmdMessageDTO) {
        log.info("invoke ImServiceApi.sendCmdMessage cmdMessageDTO:{}", JSONObject.toJSONString(cmdMessageDTO));
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCmdMessage(cmdMessageDTO);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCmdMessage error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.updatePreAuditMsgByMsgId error, e:", e);
        }
        return null;
    }

    public MsgVO sendCustomMessageToGroupWithGroupIdByAIAssistant(String from, String groupId, String msgType, Map<String, Object> content) {
        log.info("invoke ImServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant from:{}, groupId:{},msgType:{},content:{}", from, groupId, msgType, content);
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant(from, groupId, msgType, content);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageToGroupWithGroupIdByAIAssistant error, e:", e);
        }
        return null;
    }

    public GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId) {
        try {
            return imGroupCommonApi.getGroupBaseInfoByGroupId(groupId);
        } catch (Exception e) {
            log.error("[IM服务调用异常:groupCommonApi-getGroupBaseInfoByGroupId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Boolean whetherUsersChatInGroups(List<String> groupIds, Long ucUserId, Integer userType,
                                            Long startTime, Long endTime, List<Integer> msgTypeList) {
        log.info("查询时间段内用户是否存在群里聊天,groupIds:{}, ucUserId:{}, userType:{}, startTime:{}, endTime:{}, msgTypeList:{}",
                groupIds, ucUserId, userType, startTime, endTime, msgTypeList);
        try {
            CommonResponse<Boolean> response = imChatRecordApi.whetherUsersChatInGroups(groupIds, ucUserId, userType, startTime, endTime, msgTypeList);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("查询时间段内用户是否存在群里聊天异常:{}", JSONUtil.toJsonStr(response));
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-whetherUsersChatInGroups]", e);
            throw new BusinessException(e.getMessage());
        }
        return null;
    }

    public Boolean getMsgHasItBeenRead(ImMsgReadRequest imMsgReadRequest) {
        log.info("查询时间段内消息是否已读,imMsgReadRequest{}", JSONUtil.toJsonStr(imMsgReadRequest));
        try {
            CommonResponse<Boolean> response = imChatRecordApi.getMsgHasItBeenRead(imMsgReadRequest);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("查询时间段内消息是否已读异常:{}", JSONUtil.toJsonStr(response));
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-getMsgHasItBeenRead]", e);
            throw new BusinessException(e.getMessage());
        }
        return Boolean.FALSE;
    }

    public List<ImMsgRecordVO> getChatRecordsByMsgIds(List<Long> msgIds) {
        log.info("批量获取im消息,msgIds{}", JSONUtil.toJsonStr(msgIds));
        try {
            CommonResponse<List<ImMsgRecordVO>> response = imChatRecordApi.getChatRecordsByMsgIds(msgIds);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("批量获取im消息:{}", JSONUtil.toJsonStr(response));
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-getChatRecordsByMsgIds]", e);
            throw new BusinessException(e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<ChatRecordDTO> whetherUsersChatInGroupsInfosV2(ImChatRecordRequest request) {
        log.info("查询时间段内群聊天V2,request{}", JSONUtil.toJsonStr(request));
        try {
            CommonResponse<List<ChatRecordDTO>> response = imChatRecordApi.whetherUsersChatInGroupsInfosV2(request);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("时间段内群聊天异常:{}", JSONUtil.toJsonStr(response));
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-whetherUsersChatInGroupsInfosV2]", e);
            throw new BusinessException(e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<GroupBaseInfoVO> getPatientGroupByUcPatientIds(Set<Long> ucPatientIds) {
        log.info("调用IM获取患者群param:{}", JSONUtil.toJsonStr(ucPatientIds));
        try {
            CommonResponse<List<GroupBaseInfoVO>> patientGroupByUcPatientIds = imGroupCommonApi.getPatientGroupByUcPatientIds(ucPatientIds);
            if (patientGroupByUcPatientIds == null || !patientGroupByUcPatientIds.isSuccess()) {
                log.error("调用IM获取患者群异常param:{}", JSONUtil.toJsonStr(ucPatientIds));
                return Lists.newArrayList();
            }
            return Optional.of(patientGroupByUcPatientIds)
                    .map(CommonResponse::getData)
                    .orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("调用IM获取患者群异常param:{}", JSONUtil.toJsonStr(ucPatientIds), e);
        }
        return Lists.newArrayList();
    }


}
