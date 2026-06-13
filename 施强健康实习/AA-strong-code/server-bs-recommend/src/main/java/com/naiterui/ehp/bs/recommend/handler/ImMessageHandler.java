package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.support.ImMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class ImMessageHandler {

    @Autowired
    ImServiceApi imServiceApi;

    @Resource
    ImGroupCommonApi imGroupCommonApi;

    /**
     * 根据群组id发送消息到im服务
     *
     * @param from
     * @param groupId
     * @param msgType
     * @param imMessage
     */
    public void sendMessageWithGroupId(UserTypeEnum fromType, String from, String groupId, Integer msgType, ImMessage imMessage) {
        String description = fromType.getDescription();
        log.info("start sendMessageWithGroupId, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}]", description, from, groupId, msgType, imMessage);
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setTo(groupId);
        messageDTO.setData(BeanUtil.beanToMap(imMessage));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageWithGroupId success, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", description, from, groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageWithGroupId failed, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}], caused by:{}", description, from, groupId, msgType, imMessage, response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }


    /**
     * 根据doctorId和patientId发送消息到im服务
     *
     * @param from
     * @param doctorId
     * @param patientId
     * @param msgType
     * @param imMessage
     */
    public void sendMessageWithDoctorIdAndPatientId(UserTypeEnum fromType, String from, Long doctorId, Long patientId, Integer msgType, ImMessage imMessage) {
        log.info("start sendMessageWithDoctorIdAndPatientId, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}]", from, doctorId, patientId, msgType, imMessage);
        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setDoctorId(doctorId);
        messageDTO.setPatientId(patientId);
        messageDTO.setData(BeanUtil.beanToMap(imMessage));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageWithDoctorIdAndPatientId success, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}],return messageId：【{}】", from, doctorId, patientId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageWithDoctorIdAndPatientId failed, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}], caused by:{}", from, doctorId, patientId, msgType, imMessage, response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }

    /**
     * 以管理员身份给群组发送自定义消息
     *
     * @param groupId
     * @param msgType
     * @param imMessage
     * @return
     * @author lx
     * @date 2022/1/18 10:21
     */
    public void sendCustomMessageToGroupByAdmin(String groupId, Integer msgType, ImMessage imMessage) {
        log.info("start sendCustomMessageToGroupByAdmin, to:[{}] msgType:[{}] content:[{}]", groupId, msgType, imMessage);
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(msgType), BeanUtil.beanToMap(imMessage));
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendCustomMessageToGroupByAdmin success, to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendCustomMessageToGroupByAdmin failed, to:[{}] msgType:[{}] content:[{}], caused by:{}", groupId, msgType, imMessage, response.getMsg());
        }
    }

    /**
     * 发送定向消息
     *
     * @param directedMessageDTO
     */
    public MsgVO sendDirectedMessage(DirectedMessageDTO directedMessageDTO) {
        log.info("start sendDirectedMessage,sendDirectedMessage:[{}]", JSON.toJSONString(directedMessageDTO));
        CommonResponse<MsgVO> response = imServiceApi.sendDirectedMessage(directedMessageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendDirectedMessage success, directedMessageDTO:[{}],return messageId：【{}】", JSON.toJSONString(directedMessageDTO), msgId);
            return response.getData();
        } else {
            log.error("sendDirectedMessage failed, directedMessageDTO:[{}], caused by:{}", JSON.toJSONString(directedMessageDTO), response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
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
     * 获取群成员
     *
     * @param groupId
     */
    public GroupMemberVO getGroupMembers(String groupId) {
        log.info("start getGroupMembers,groupId:[{}]", groupId);
        CommonResponse<GroupMemberVO> response = imGroupCommonApi.getGroupMembers(groupId);
        if (response != null && response.isSuccess()) {
            log.info("sendDirectedMessage success, getGroupMembers:[{}],return response：【{}】", groupId, JSON.toJSONString(response));
            return response.getData();
        } else {
            log.error("sendDirectedMessage failed, getGroupMembers:[{}], caused by:{}", groupId, response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }

    /**
     * 获取三方群id
     *
     * @param owner
     * @param ucPatientId
     * @return
     */
    public String getGroupIdByOwnerAndPatientId(Long owner, Long ucPatientId) {
        log.info("start getGroupIdByOwnerAndPatientId,owner:{}, ucPatientId:{}", owner, ucPatientId);
        CommonResponse<String> result = imServiceApi.getGroupIdByOwnerAndPatientId(owner, ucPatientId);
        if (result != null && result.isSuccess()) {
            log.info("getGroupIdByOwnerAndPatientId success,return response：【{}】", JSONUtil.toJsonStr(result));
            return result.getData();
        } else {
            log.error("getGroupIdByOwnerAndPatientId failed,caused by:{}", result);
            throw new BusinessException("获取三方群id失败");
        }
    }
}
