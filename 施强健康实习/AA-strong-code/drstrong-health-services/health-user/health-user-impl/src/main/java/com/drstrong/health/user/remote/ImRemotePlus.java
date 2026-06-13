package com.drstrong.health.user.remote;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.AllGroupMemberVO;
import com.drstrong.health.imapi.domain.vo.CreatPrivateGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.dto.response.DoctorPatientInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/8/15
 */


@Slf4j
@Component
public class ImRemotePlus {

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    public DoctorPatientInfoResponse getDoctorPatientInfo(String groupId) {
        DoctorPatientInfoResponse result = new DoctorPatientInfoResponse().setGroupId(groupId);
        try {
            if (groupId == null) {
                return result;
            }
            GroupBaseInfoVO baseInfoVO = getGroupBaseInfoByGroupId(groupId);
            if (baseInfoVO != null) {
                BeanUtils.copyProperties(baseInfoVO, baseInfoVO);
                handleDoctorPatientInfo(result, baseInfoVO);
            }

            return result;
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatIdByGroupType]", e);
        }
        return result;
    }

    private void handleDoctorPatientInfo(DoctorPatientInfoResponse result, GroupBaseInfoVO baseInfoVO) {
        // 处理医患群
        if (Objects.equals(baseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            result.setGroupType(baseInfoVO.getGroupType()).setUcDoctorId(baseInfoVO.getOwner()).setUcPatientId(Long.valueOf(baseInfoVO.getGroupBusinessId()));
        }
        // 处理患者私聊群
        if (Objects.equals(baseInfoVO.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            result.setGroupType(baseInfoVO.getGroupType()).setUcPatientId(baseInfoVO.getOwner()).setUcDoctorId(Long.valueOf(baseInfoVO.getGroupBusinessId()));
        }
    }

    public PatientGroupChatIdDTO getPatientGroupChatIdByGroupType(Long ucPatientId, Long ucDoctorId, Integer groupType) {
        try {
            CommonResponse<PatientGroupChatIdDTO> result = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取群聊信息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatIdByGroupType] ucPatientId,:{},ucDoctorId :{},groupType:{},result:{}", ucPatientId, ucDoctorId, groupType, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatIdByGroupType]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public CreatPrivateGroupVO createPatientPrivateGroup(CreatePrivateGroupDTO createPrivateGroupDTO) {
        try {
            CommonResponse<CreatPrivateGroupVO> result = imServiceApi.createPrivateGroup(createPrivateGroupDTO);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("创建私聊群失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-createPrivateGroup] param:{},result:{}", JSONUtil.toJsonStr(createPrivateGroupDTO), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-createPrivateGroup]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public MsgVO sendCustomMessageToGroupByAdmin(String groupId, Integer msgType, Map<String, Object> content) {
        try {
            CommonResponse<MsgVO> result = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, StrUtil.toString(msgType), content);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("发送自定义消息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-sendCustomMessageToGroupByAdmin] groupId:{},msgType:{},content:{},result:{}", groupId, msgType, content, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-sendCustomMessageToGroupByAdmin]", e);
            throw new BusinessException(e.getMessage());
        }
    }


    public MsgVO sendTextMessageToGroup(String from, String groupId, String content) {
        try {
            CommonResponse<MsgVO> result = imServiceApi.sendTextMessageToGroup(from, groupId, content);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("发送文本消息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-sendTextMessageToGroup] from:{},groupId:{},content:{},result:{}", from, groupId, content, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-sendTextMessageToGroup]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public MsgVO sendDirectedMessage(DirectedMessageDTO directedMessageDTO) {
        log.info("[IM服务调用入参:imServiceApi-sendDirectedMessage] param:{}", JSONUtil.toJsonStr(directedMessageDTO));
        try {
            CommonResponse<MsgVO> result = imServiceApi.sendDirectedMessage(directedMessageDTO);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("发送定向消息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-sendDirectedMessage] param:{},result:{}", JSONUtil.toJsonStr(directedMessageDTO), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-sendDirectedMessage]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId) {
        try {
            return imGroupCommonApi.getGroupBaseInfoByGroupId(groupId);
        } catch (Exception e) {
            log.error("[IM服务调用异常:imGroupCommonApi-getGroupBaseInfoByGroupId]", e);
            throw new BusinessException(e.getMessage());
        }
    }


    public List<NormalMessageVO> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO recordDTO) {
        try {
            return imChatRecordApi.getGroupLastLimitChatRecords(recordDTO);
        } catch (Exception e) {
            log.error("[IM服务调用异常:imGroupCommonApi-getGroupLastLimitChatRecords]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public MsgVO sendCustomMessageWithPatientDoctor(CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO) {
        try {
            CommonResponse<MsgVO> result = imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
            if (!result.isSuccess()) {
                log.error("IM服务调用异常-imServiceApi-sendCustomMessageWithPatientDoctor，param:{}, result:{}", customMessagePatientDoctorDTO, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("IM服务调用成功-imServiceApi-sendCustomMessageWithPatientDoctor，param:{}, result:{}", customMessagePatientDoctorDTO, result);
            return result.getData();
        }catch (Exception e) {
            log.error("IM服务调用异常-imServiceApi-sendCustomMessageWithPatientDoctor，param:{}, error:{}", customMessagePatientDoctorDTO, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public MsgVO sendCustomMessageAndExtWithPatientDoctor(CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO) {
        try {
            CommonResponse<MsgVO> result = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(customMessagePatientDoctorDTO);
            if (!result.isSuccess()) {
                log.error("IM服务调用异常-imServiceApi-sendCustomMessageAndExtWithPatientDoctor，param:{}, result:{}", customMessagePatientDoctorDTO, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("IM服务调用成功-imServiceApi-sendCustomMessageAndExtWithPatientDoctor，param:{}, result:{}", customMessagePatientDoctorDTO, result);
            return result.getData();
        }catch (Exception e) {
            log.error("IM服务调用异常-imServiceApi-sendCustomMessageAndExtWithPatientDoctor，param:{}, error:{}", customMessagePatientDoctorDTO, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<GroupBaseInfoVO> getPatientGroupByUcPatientIds(@RequestBody Set<Long> ucPatientIds) {
        try {
            log.info("[IM服务调用:getPatientGroupByUcPatientIds] 入参  ucPatientIds:{}", ucPatientIds);
            CommonResponse<List<GroupBaseInfoVO>> result = imGroupCommonApi.getPatientGroupByUcPatientIds(ucPatientIds);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[IM服务调用:getPatientGroupByUcPatientIds]", e);
        }
        return new ArrayList<>();
    }

    public ChatRecordDTO getRecentCommunicateMsg(@RequestParam(value = "groupIdList") List<String> groupIdList,
                                                 @RequestParam(value = "ucUserId", required = false) Long ucUserId,
                                                 @RequestParam(value = "userType") Integer userType,
                                                 @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                 @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList) {
        try {
            log.info("[IM服务调用:getRecentCommunicateMsg] 入参  groupIdList:{}, ucUserId:{}, userType:{}, msgTypeList:{}, notMsgTypeList:{}", groupIdList, ucUserId, userType, msgTypeList, notMsgTypeList);
            CommonResponse<ChatRecordDTO> result = imChatRecordApi.getRecentCommunicateMsg(groupIdList, ucUserId, userType, msgTypeList, notMsgTypeList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[IM服务调用:getRecentCommunicateMsg]", e);
        }
        return null;
    }

    public List<ChatRecordDTO> getEveryGroupRecentCommunicateMsgList(@RequestParam("groupIdList") List<String> groupIdList,
                                                                     @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                     @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList) {
        try {
            log.info("[IM服务调用:getEveryGroupRecentCommunicateMsgList] 入参  groupIdList:{}, msgTypeList:{}, notMsgTypeList:{}", groupIdList, msgTypeList, notMsgTypeList);
            CommonResponse<List<ChatRecordDTO>> result = imChatRecordApi.getEveryGroupRecentCommunicateMsgList(groupIdList, msgTypeList, notMsgTypeList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[IM服务调用:getEveryGroupRecentCommunicateMsgList]", e);
        }
        return null;
    }

    public AllGroupMemberVO getAllGroupMembers(@RequestParam("groupId") String groupId) {
        try {
            log.info("[IM服务调用:getAllGroupMembers] 入参  groupId:{}", groupId);
            CommonResponse<AllGroupMemberVO> result = imServiceApi.getAllGroupMembers(groupId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[IM服务调用:getAllGroupMembers]", e);
        }
        return null;
    }

    public String getGroupIdByOwnerAndPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        try {
            log.info("[IM服务调用:getGroupIdByOwnerAndPatientId] 入参  ucDoctorId:{}, ucPatientId={}", ucDoctorId, ucPatientId);
            if (null == ucDoctorId || null == ucPatientId) {
                return null;
            }
            CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            if (null != groupIdResult && groupIdResult.isSuccess()) {
                return groupIdResult.getData();
            }
        } catch (Exception e) {
            log.error("[IM服务调用:getGroupIdByOwnerAndPatientId]", e);
        }
        return null;
    }

}
