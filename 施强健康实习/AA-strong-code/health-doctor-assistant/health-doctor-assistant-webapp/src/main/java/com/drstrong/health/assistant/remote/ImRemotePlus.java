package com.drstrong.health.assistant.remote;

import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.feign.ImFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImDoctorGroupApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.DoctorDaGroupDTO;
import com.drstrong.health.imapi.domain.dto.FilterGroupMembersDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/15
 */
@Slf4j
@Component
public class ImRemotePlus {

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ImDoctorGroupApi imDoctorGroupApi;

    @Resource
    private ImGroupCommonApi groupCommonApi;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImFeignClient imFeignClient;

    public PatientGroupChatIdDTO getPatientGroupChatId(Long ucPatientId, Long ucDoctorId) {
        try {
            CommonResponse<PatientGroupChatIdDTO> result = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取群聊信息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatId] ucPatientId,:{},ucDoctorId :{},result:{}", ucPatientId, ucDoctorId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatId]", e);
            throw new BusinessException(e.getMessage());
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

    public DoctorDaGroupVO joinAndGetDoctorDaGroup(DoctorDaGroupDTO dto) {
        if (Objects.isNull(dto)) {
            log.error("获取医生私聊群参数不能为空");
            return null;
        }
        try {
            CommonResponse<DoctorDaGroupVO> response = groupCommonApi.joinAndGetDoctorDaGroup(dto);
            if (response == null || !response.isSuccess()) {
                log.error("调用IM获取医生私聊群异常param：{} ,response:{}", JSONUtil.toJsonStr(dto), JSONUtil.toJsonStr(response));
                return null;
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群异常param：{}", JSONUtil.toJsonStr(dto), e);
        }
        return null;
    }

    public String getDoctorDaGroupId(Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId)) {
            log.error("获取医生私聊群ID参数不能为空");
            return null;
        }
        try {
            CommonResponse<String> response = groupCommonApi.getDoctorDaGroupId(ucDoctorId);
            if (response == null || !response.isSuccess()) {
                log.error("调用IM获取医生私聊群ID异常param：{} ,response:{}", ucDoctorId, JSONUtil.toJsonStr(response));
                return null;
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群ID异常param：{}", ucDoctorId, e);
        }
        return null;
    }

    public DoctorDaGroupVO getDoctorDaGroupInfo(Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId)) {
            log.error("获取医生私聊群信息参数不能为空");
            return null;
        }
        try {
            CommonResponse<DoctorDaGroupVO> response = groupCommonApi.getDoctorDaGroupInfo(ucDoctorId);
            if (response == null || !response.isSuccess()) {
                log.error("调用IM获取医生私聊群信息异常param：{} ,response:{}", ucDoctorId, JSONUtil.toJsonStr(response));
                return null;
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群信息异常param：{}", ucDoctorId, e);
        }
        return null;
    }

    public GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(Long owner, String groupBusinessId, Integer groupType) {
        try {
            return groupCommonApi.getGroupBaseInfoByBusinessInfo(owner, groupBusinessId, groupType);
        } catch (Exception e) {
            log.error("[IM服务调用异常:groupCommonApi-getGroupBaseInfoByBusinessInfo]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void removeGroupMember(String groupId, Long ucDoctorId, UserTypeEnum userTypeEnum) {
        try {
            CommonResponse<Void> response = imServiceApi.removeGroupMember(groupId, ucDoctorId, userTypeEnum);
            if (!response.isSuccess()) {
                log.error("调用IM服务删除群成员异常:{}", response);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-removeGroupMember]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public FilterMemberInGroupsVO filterMemberInGroups(FilterGroupMembersDTO filterGroupMembersDTO) {
        try {
            CommonResponse<FilterMemberInGroupsVO> response = imDoctorGroupApi.filterMemberInGroups(filterGroupMembersDTO);
            if (!response.isSuccess()) {
                log.error("调用IM服务过滤是否在群聊异常:{}", response);
                throw new BusinessException("调用IM过滤群组失败");
            }
            return response.getData();
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-filterMemberInGroups]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Map<Long, String> getBatchDoctorDaGroupId(List<Long> ucDoctorIds) {
        if (CollectionUtils.isEmpty(ucDoctorIds)) {
            log.error("获取医生私聊群列表ID参数不能为空");
            return new HashMap<>();
        }
        try {
            CommonResponse<Map<Long, String>> response = groupCommonApi.getBatchDoctorDaGroupId(ucDoctorIds);
            if (!response.isSuccess() && MapUtil.isEmpty(response.getData())){
                log.error("调用IM获取医生私聊群ID异常param：{} ,response:{}", ucDoctorIds, JSONUtil.toJsonStr(response));
                return new HashMap<>();
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群ID异常param：{}", ucDoctorIds, e);
        }
        return new HashMap<>();
    }

    public List<FilterNoResponseEntity> filterNoResponseAndGetEffectiveChatRecords(List<FilterNoResponseEntity> request) {
        try {
            CommonResponse<List<FilterNoResponseEntity>> response = imChatRecordApi.filterNoResponseAndGetEffectiveChatRecords(request);
            if (!response.isSuccess()) {
                log.error("调用IM服务过滤出指定时间内未回复的数据异常:{}", response);
                throw new BusinessException("调用IM过滤出指定时间内未回复的数据失败");
            }
            return response.getData();
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-filterNoResponseResult]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void sendCmdMessageBatch(CmdMessageDTO dto) {
        try {
            CommonResponse<MsgVO> response = imServiceApi.sendCmdMessageBatch(dto);
            if (!response.isSuccess()) {
                log.error("调用IM服务发送透传消息异常:{}", response);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-sendCmdMessageBatch]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 判断消息是否已读
     *
     * @param msgId
     * @param ucUserId
     * @param identityType
     * @return
     */
    public Boolean checkMsgRead(Long msgId, Long ucUserId, Integer identityType) {
        try {
            CommonResponse<Boolean> response = imServiceApi.checkMsgRead(msgId, ucUserId, identityType);
            if (!response.isSuccess()) {
                log.error("调用IM服务判断消息是否已读异常:{}", response);
                throw new BusinessException("调用IM判断消息是否已读失败");
            }
            return response.getData();
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-checkMsgRead]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 查询免打扰列表
     *
     * @return
     */
    public List<String> getUserNoDisturbGroupList(){
        try {
            CommonResponse<List<String>> response = imFeignClient.getUserNoDisturbGroupList();
            if (!response.isSuccess()) {
                log.error("调用IM服务查询免打扰列表异常:{}", response);
                throw new BusinessException("调用IM查询免打扰列表失败");
            }
            return response.getData();
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getUserNoDisturbGroupList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Boolean getPushSwitch(Long doctorUcId, Integer role) {
        try {
            CommonResponse<Boolean> response = imFeignClient.getPushSwitch(doctorUcId, role);
            if (!response.isSuccess()) {
                log.error("调用IM服务查询获取接收新消息通知异常:{}", response);
                throw new BusinessException("调用IM查询获取接收新消息通知失败");
            }
            return response.getData();
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getPushSwitch]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void updateChatSummaryWorkOrderIds(ChatSummaryUpdateVO chatSummaryUpdateVO) {
        try {
            CommonResponse<Void> response = imServiceApi.updateChatSummaryWorkOrderIds(chatSummaryUpdateVO);
            if (!response.isSuccess()) {
                log.error("调用IM服务修改小结工单id异常:{}", response);
                throw new BusinessException("调用IM服务修改小结工单id失败");
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-updateChatSummaryWorkOrderIds]", e);
            throw new BusinessException(e.getMessage());
        }
    }


}
