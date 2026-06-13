package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.feign.ImFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.enums.ErrorCodeEnum;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ImFeignPro {
    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ImFeignClient imFeignClient;

    /**
     * 聊天记录查询
     * @param groupIds 群组
     * @param ucUserId 用户
     * @param userType 用户类型
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param msgTypeList 消息类型
     * @param notMsgTypeList 不包含的消息类
     * @return 消息详情
     */
    public List<ChatRecordDTO> whetherUsersChatInGroupsInfos(List<String> groupIds, Long ucUserId, Integer userType, Long startTime, Long endTime, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        try {
            log.info("获取聊天记录groupIds:{},ucUserId:{} userType:{} startTime:{} endTime:{} msgTypeList:{} notMsgTypeList:{}", groupIds,ucUserId,userType,startTime,endTime,msgTypeList,notMsgTypeList);
            CommonResponse<List<ChatRecordDTO>> response = imChatRecordApi.whetherUsersChatInGroupsInfos(groupIds, ucUserId, userType, startTime, endTime, msgTypeList, notMsgTypeList);
            log.info("获取聊天记录response:{}", response);
            if (response != null && response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                return response.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:whetherUsersChatInGroupsInfos]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    /**
     * 聊天记录查询
     */
    public List<ChatRecordDTO> whetherUsersChatInGroupsInfosV2(ImChatRecordRequest request) {
        try {
            log.info("获取聊天记录 ImChatRecordRequest:{}", request);
            CommonResponse<List<ChatRecordDTO>> response = imChatRecordApi.whetherUsersChatInGroupsInfosV2(request);
            log.info("获取聊天记录response:{}", response);
            if (response != null && response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                return response.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:whetherUsersChatInGroupsInfos]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public ChatRecordDTO getRecentCommunicateMsg(List<String> groupIdList, Long ucUserId, Integer userType, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        try {
            log.info("获取聊天记录groupIds:{},ucUserId:{} userType:{} msgTypeList:{} notMsgTypeList:{}", groupIdList, ucUserId, userType, msgTypeList, notMsgTypeList);
            CommonResponse<ChatRecordDTO> response = imChatRecordApi.getRecentCommunicateMsg(groupIdList, ucUserId, userType, msgTypeList, notMsgTypeList);
            log.info("获取聊天记录response:{}", response);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                return new ChatRecordDTO();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:getRecentCommunicateMsg]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ChatRecordDTO> getEveryGroupRecentCommunicateMsgList(List<String> groupIdList, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        try {
            log.info("获取聊天记录groupIdList:{} msgTypeList:{} notMsgTypeList:{}", groupIdList, msgTypeList, notMsgTypeList);
            CommonResponse<List<ChatRecordDTO>> response = imChatRecordApi.getEveryGroupRecentCommunicateMsgList(groupIdList, msgTypeList, notMsgTypeList);
            log.info("获取聊天记录response:{}", response);
            if (response != null && response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                return response.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:getEveryGroupRecentCommunicateMsgList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public AllGroupMemberVO getAllGroupMembers(String groupId) {
        try {
            log.info("根据群id获取成员信息，groupId:{}", groupId);
            CommonResponse<AllGroupMemberVO> response = imServiceApi.getAllGroupMembers(groupId);
            log.info("根据群id获取成员信息，response:{}", response);
            if (response != null && response.isSuccess() && Objects.nonNull(response.getData())) {
                return response.getData();
            } else {
                return new AllGroupMemberVO();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:getAllGroupMembers]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderGroupInfoDTO> getWorkOrderGroupInfoByUcUserIds(List<BatchQueryGroupDTO> ucUserIds) {
        try {
            log.info("getWorkOrderGroupInfoByUcUserIds入参:{}", JSON.toJSONString(ucUserIds));
            CommonResponse<List<WorkOrderGroupInfoDTO>> result = imServiceApi.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
            log.info("getWorkOrderGroupInfoByUcUserIds返参:{}", JSON.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("获取群组信息错误", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Lists.newArrayList();
    }

    public List<WorkOrderGroupInfoDTO> batchQueryWorkOrderGroupInfos(List<BatchQueryGroupDTO> queryGroupDTOS) {
        try {
            CommonResponse<List<WorkOrderGroupInfoDTO>> result = imServiceApi.batchQueryWorkOrderGroupInfos(queryGroupDTOS);
            if (result != null && result.isSuccess()) {
                return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("批量获取群组信息错误", e);
        }
        return Lists.newArrayList();
    }

    public List<GroupAndChatVo> getImMessage(Long ucDoctorId, Long ucPatientId, Long sendUser,Integer userType, Long beginTimeStamp, Long endTimeStamp) {
        try {
            log.info("查询IM消息，ucDoctorId:{},ucPatientId:{},sendUser:{},userType:{},beginTimeStamp:{},endTimeStamp:{}", ucDoctorId, ucPatientId, sendUser,userType, beginTimeStamp, endTimeStamp);
            CommonResponse<List<GroupAndChatVo>> result = imFeignClient.getGroupAndChatByCondition(ucDoctorId, ucPatientId, beginTimeStamp, endTimeStamp);
            if (!result.isSuccess()){
                log.error("查询IM消息失败，message:{}", result.getMsg());
                throw new BusinessException(ErrorCodeEnum.REMOTE_API_ERROR.getCode(), ErrorCodeEnum.REMOTE_API_ERROR.getName());
            }
            //把查询到的IM消息记录转换成埋点数据格式返回
            log.info("查询IM消息成功，message:{}", result.getMsg());
            if (CollUtil.isNotEmpty(result.getData())){
                //过滤出自己发的消息
                result.getData().stream()
                        .filter(item -> CollUtil.isNotEmpty(item.getChatRecordVOS()))
                        .forEach(group -> group.setChatRecordVOS(group.getChatRecordVOS().stream().filter(record -> record.getFrom().equals(UserUtil.getEmUserId(sendUser,userType))).collect(Collectors.toList())));
                log.info("过滤出自己发的IM消息成功，message:{}", result.getData());
                return result.getData();
            }
            return Collections.emptyList();
        }catch (Exception e){
            log.error("查询IM消息失败, error:{}", e.getMessage());
            throw new BusinessException(ErrorCodeEnum.REMOTE_API_ERROR.getCode(), ErrorCodeEnum.REMOTE_API_ERROR.getName());
        }

    }

    public PatientGroupChatIdDTO getPatientGroupChatIdByGroupType(Long ucPatientId, Long ucDoctorId, Integer groupType) {
        try {
            log.info("通过医患用户中心id获取群聊信息ucPatientId:{} ucDoctorId:{} groupType:{}", ucPatientId, ucDoctorId, groupType);
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            log.info("通过医患用户中心id获取群聊信息response:{}", response);
            if (response != null && response.isSuccess() && Objects.nonNull(response.getData())) {
                return response.getData();
            } else {
                return new PatientGroupChatIdDTO();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:getPatientGroupChatIdByGroupType]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<GroupBaseInfoVO> checkMultiGroupReadStatus(CheckMultiGroupReadDTO request) {
        try {
            log.info("通过医患id和群组类型判断最后一条消息是否已读ucPatientId:{} ucDoctorId:{} groupType:{}", request.getUcPatientId(), request.getUcDoctorId(), request.getGroupTypeList());
            CommonResponse<List<GroupBaseInfoVO>> response = imFeignClient.checkMultiGroupReadStatus(request);
            log.info("通过医患id和群组类型判断最后一条消息是否已读结果response:{}", response);
            if (response != null && response.isSuccess()) {
                return response.getData();
            }else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[im服务调用异常:checkMultiGroupReadStatus]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public String createAIChatSummary(CreateChatSummaryVO createChatSummaryVO) {
        try {
            log.info("生成AI沟通小结param:{}", JSONUtil.toJsonStr(createChatSummaryVO));
            CommonResponse<String> response = imServiceApi.createAIChatSummary(createChatSummaryVO);
            log.info("生成AI沟通小结response:{}", response);
            if (response != null && response.isSuccess()) {
                return response.getData();
            } else {
                return StrUtil.EMPTY;
            }
        } catch (Exception e) {
            log.error("[im服务调用异常:createAIChatSummary]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public MsgVO sendTextMessageToGroup(String from, String groupId, String content) {
        try {
            log.info("向群中发送文本信息,from:{},groupId:{},content:{}", from, groupId, content);
            CommonResponse<MsgVO> response = imServiceApi.sendTextMessageToGroup(from, groupId, content);
            log.info("向群中发送文本信息:{}", response);
            if (response != null && response.isSuccess()) {
                return response.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[im服务调用异常:sendTextMessageToGroup]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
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


    public Boolean getMsgHasItBeenRead(ImMsgReadRequest imMsgReadRequest) {
        try {
            log.info("查询消息是否已读, param:{}", JSONUtil.toJsonStr(imMsgReadRequest));
            CommonResponse<Boolean> response = imChatRecordApi.getMsgHasItBeenRead(imMsgReadRequest);
            log.info("查询消息是否已读结果, response:{}", response);
            if (response != null && response.isSuccess()) {
                return response.getData();
            } else {
                log.error("调用IM服务查询消息是否已读异常:{}", response);
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-getMsgHasItBeenRead]", e);
            return Boolean.FALSE;
        }
    }

}
