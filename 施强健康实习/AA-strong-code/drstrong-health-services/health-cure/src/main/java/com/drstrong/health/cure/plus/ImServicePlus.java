package com.drstrong.health.cure.plus;


import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class ImServicePlus {

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    /**
     * 获取医患群聊id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public CommonResponse<String> getGroupId(Long ucDoctorId, Long ucPatientId) {
        CommonResponse<String> response = null;
        try {
            log.info("调用IM获取医患群聊id，Param:ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId);
            response = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        } catch (Exception e) {
            log.error("调用IM获取医患群聊id异常，ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId, e);
        }
        log.warn("调用IM获取医患群聊id成功，ucDoctorId：{}， ucPatientId:{}, result：{}", ucDoctorId, ucPatientId, response);
        return response;
    }

    /**
     * 获取医患群聊id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public String getGroupIdNew(Long ucDoctorId, Long ucPatientId) {
        try {
            log.info("调用IM获取医患群聊id，Param:ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId);
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            if (null != response && response.isSuccess()) {
                return response.getData();
            }
            log.warn("调用IM获取医患群聊id，ucDoctorId：{}， ucPatientId:{}, result：{}", ucDoctorId, ucPatientId, response);
        } catch (Exception e) {
            log.error("调用IM获取医患群聊id异常，ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId, e);
        }
        return CharSequenceUtil.EMPTY;
    }

    /**
     * 获取私聊群id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public PatientGroupChatIdDTO getPatientGroupChatIdByGroupType(Long ucPatientId, Long ucDoctorId, Integer groupType) {
        try {
            log.info("调用IM获取私聊群id，Param:ucDoctorId：{}， ucPatientId:{}, groupType:{}", ucDoctorId, ucPatientId, groupType);
            CommonResponse<PatientGroupChatIdDTO> privateGroup = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            if (null != privateGroup && privateGroup.isSuccess()) {
                return privateGroup.getData();
            }
            log.warn("调用IM获取私聊群id，ucDoctorId：{}， ucPatientId:{}, result：{}", ucDoctorId, ucPatientId, privateGroup);
        } catch (Exception e) {
            log.error("调用IM获取私聊群id异常，ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * 获取私聊群id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public PrivateGroupVO getPrivateGroup(Long ucDoctorId, Long ucPatientId) {
        try {
            log.info("调用IM获取私聊群id，Param:ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId);
            CommonResponse<PrivateGroupVO> privateGroup = imServiceApi.getPrivateGroup(ucDoctorId, ucPatientId);
            if (null != privateGroup && privateGroup.isSuccess()) {
                return privateGroup.getData();
            }
            log.warn("调用IM获取私聊群id，ucDoctorId：{}， ucPatientId:{}, result：{}", ucDoctorId, ucPatientId, privateGroup);
        } catch (Exception e) {
            log.error("调用IM获取私聊群id异常，ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    /**
     * 时间段内是否回复过消息
     *
     * @param groupId
     * @param bdUcId
     * @param startTime
     * @param endTime
     * @return
     */
    public CommonResponse<Boolean> bdWhetherReplyMessage(String groupId, Long bdUcId, Long startTime, Long endTime) {
        CommonResponse<Boolean> response = null;
        try {
            log.info("时间段内销售是否在私聊群中发过消息，Param:groupId：{},bdUcId:{},startTime:{},endTime:{}", groupId, bdUcId, startTime, endTime);
            response = imChatRecordApi.bdWhetherReplyMessage(groupId, bdUcId, startTime, endTime);
        } catch (Exception e) {
            log.error("时间段内销售是否在私聊群中发过消息，Param:groupId：{},bdUcId:{},startTime:{},endTime:{}", groupId, bdUcId, startTime, endTime, e);
        }
        return response;
    }

    /**
     * 查询群组信息
     *
     * @param groupId
     * @return
     */
    public GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId) {
        GroupBaseInfoVO groupBaseInfoVO = null;
        try {
            log.info("通过groupId查询群信息，Param:groupId：{}", groupId);
            groupBaseInfoVO = imGroupCommonApi.getGroupBaseInfoByGroupId(groupId);
        } catch (Exception e) {
            log.error("通过groupId查询群信息，Param:groupId：{}", groupId, e);
        }
        return groupBaseInfoVO;
    }

    /**
     * 发送定向im消息
     *
     * @param directedMessageDTO
     * @return
     */
    public CommonResponse<MsgVO> sendDirectedMessage(DirectedMessageDTO directedMessageDTO) {
        CommonResponse<MsgVO> response = null;
        try {
            log.info("发送定向消息，Param:directedMessageDTO：{}", JSONUtil.toJsonStr(directedMessageDTO));
            response = imServiceApi.sendDirectedMessage(directedMessageDTO);
        } catch (Exception e) {
            log.error("发送定向消息，Param:directedMessageDTO：{}", JSONUtil.toJsonStr(directedMessageDTO), e);
        }
        log.warn("发送定向消息，Param:directedMessageDTO：{}, result：{}", JSONUtil.toJsonStr(directedMessageDTO), response);
        return response;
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

    public MsgVO sendCustomMessageToGroupByAdmin(String groupId, Integer msgType, Map<String, Object> content) {
        log.info("invoke ImServiceApi.sendCustomMessageToGroupByAdmin groupId:{},msgType:{},content:{}", groupId, msgType, content);
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, StrUtil.toString(msgType), content);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageToGroupByAdmin error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageToGroupByAdmin error, e:", e);
        }
        return null;
    }

    public MsgVO sendCustomMessageWithGroup(CustomMessageDTO customMessageDTO) {
        log.info("invoke ImServiceApi.sendCustomMessageWithGroup customMessageDTO:{}", JSONUtil.toJsonStr(customMessageDTO));
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageWithGroup error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageWithGroup error, e:", e);
        }
        return null;
    }

    public GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(Long owner, String groupBusinessId, Integer groupType) {
        try {
            return imGroupCommonApi.getGroupBaseInfoByBusinessInfo(owner, groupBusinessId, groupType);
        } catch (Exception e) {
            log.error("[IM服务调用异常:groupCommonApi-getGroupBaseInfoByBusinessInfo]", e);
            throw new BusinessException(e.getMessage());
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
    public MsgVO sendCustomMessageAndExtWithGroup(CustomMessageDTO customMessageDTO) {
        log.info("invoke ImServiceApi.sendCustomMessageAndExtWithGroup customMessageDTO:{}", JSONUtil.toJsonStr(customMessageDTO));
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageAndExtWithGroup(customMessageDTO);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageAndExtWithGroup error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageAndExtWithGroup error, e:", e);
        }
        return null;
    }

    public MsgVO sendCustomMessageAndExtToGroupByAdmin(CustomMessageAndExtDTO customMessageDTO) {
        log.info("invoke ImServiceApi.sendCustomMessageAndExtToGroupByAdmin customMessageDTO:{}", JSONUtil.toJsonStr(customMessageDTO));
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageAndExtToGroupByAdmin(customMessageDTO);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageWithGroup error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageAndExtToGroupByAdmin error, e:", e);
        }
        return null;
    }

    public String getDoctorDaGroupId(Long ucDoctorId) {
        try {
            log.info("获取医生私聊群ID，Param:ucDoctorId：{}", ucDoctorId);
            CommonResponse<String> response = imGroupCommonApi.getDoctorDaGroupId(ucDoctorId);
            if (null != response && response.isSuccess()) {
                return response.getData();
            }
            log.warn("获取医生私聊群ID，ucDoctorId：{}, result：{}", ucDoctorId, response);
        } catch (Exception e) {
            log.error("获取医生私聊群ID，ucDoctorId：{}", ucDoctorId, e);
        }
        return CharSequenceUtil.EMPTY;
    }

}
