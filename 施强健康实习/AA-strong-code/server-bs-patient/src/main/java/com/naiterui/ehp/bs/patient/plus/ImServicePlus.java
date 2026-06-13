package com.naiterui.ehp.bs.patient.plus;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.BatchGroupIdsDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.PatientDoctorGroupIdDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class ImServicePlus {

    @Autowired
    ImServiceApi imServiceApi;


    /**
     * 获取医患群聊id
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
     * 根据医患、群里类型获取群聊id
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public PatientGroupChatIdDTO getPatientGroupChatIdByGroupType(Long ucPatientId, Long ucDoctorId,Integer groupType) {
        try {
            log.info("调用IM获取医患群聊id，Param:ucDoctorId：{}， ucPatientId:{},groupType:{}", ucDoctorId, ucPatientId,groupType);
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            log.info("调用IM获取医患群聊id，result:{}", JSON.toJSONString(response));
            if (Objects.nonNull(response) && response.isSuccess()) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("调用IM获取医患群聊id异常，ucDoctorId：{}， ucPatientId:{}", ucDoctorId, ucPatientId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public void sendDirectedMessage(DirectedMessageDTO directedMessageDTO) {
        log.info("start sendDirectedMessage,sendDirectedMessage:[{}]", JSON.toJSONString(directedMessageDTO));
        CommonResponse<MsgVO> response = imServiceApi.sendDirectedMessage(directedMessageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendDirectedMessage success, directedMessageDTO:[{}],return messageId：【{}】", JSON.toJSONString(directedMessageDTO), msgId);
        } else {
            log.error("sendDirectedMessage failed, directedMessageDTO:[{}], caused by:{}", JSON.toJSONString(directedMessageDTO), response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }

    public List<PatientDoctorGroupIdDTO> batchGroupIds(List<BatchGroupIdsDTO> queryGroupDTOS) {
        try {
            CommonResponse<List<PatientDoctorGroupIdDTO>> response = imServiceApi.batchGroupIds(queryGroupDTOS);
            if (Objects.nonNull(response) && response.isSuccess()) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("批量获取医患下三方群和私聊群，request:{}", JSON.toJSONString(queryGroupDTOS), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public PrivateGroupMemberInfoVO getChatGroupMemberInfo(String groupId) {
        try {
            CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(groupId);
            if (Objects.nonNull(response) && response.isSuccess()) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("获取群成员信息，request:{}", groupId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

}
