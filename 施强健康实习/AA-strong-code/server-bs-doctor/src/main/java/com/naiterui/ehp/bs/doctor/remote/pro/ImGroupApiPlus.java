package com.naiterui.ehp.bs.doctor.remote.pro;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.imapi.api.ImDoctorGroupApi;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.payment.constants.ResultStatus;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/05/20
 */
@Component
@Slf4j
public class ImGroupApiPlus {

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ImDoctorGroupApi imDoctorGroupApi;

    /**
     * 批量处理医生入医生团队群
     *
     * @param request
     * @return
     */
    public String simpleJoinDoctorTeam(SimpleJoinDoctorTeamDTO request) {

        if (ObjectUtil.isNull(request)) {
            log.error("批量处理医生入医生团队群");
            return StrUtil.EMPTY;
        }
        try {
            CommonResponse<String> response = imDoctorGroupApi.simpleJoinDoctorTeam(request);
            log.info("批量处理医生入医生团队群,request ={}, response:{}", request, response);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("invoke simpleJoinDoctorTeam an error occurred!", e);
        }
        log.info("批量处理医生入医生团队群,request:{}", request);
        return StrUtil.EMPTY;
    }

    @Resource
    private ImChatRecordApi imChatRecordApi;

    /**
     * 获取医生私聊群id
     *
     * @param ucDoctorId
     * @return
     */
    public String getDoctorDaGroupId(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("查询医生私聊群Id参数不能为空");
            return StrUtil.EMPTY;
        }
        try {
            CommonResponse<String> response = imGroupCommonApi.getDoctorDaGroupId(ucDoctorId);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("invoke getDoctorDaGroupId an error occurred!", e);
        }
        log.info("医生私聊群不存在,ucDoctorId:{}", ucDoctorId);
        return StrUtil.EMPTY;
    }

    /**
     * 加入/获取医生私聊群信息
     *
     * @param dto
     * @return
     */
    public DoctorDaGroupVO joinAndGetDoctorDaGroup(DoctorDaGroupDTO dto) {
        if (Objects.isNull(dto)) {
            log.error("获取医生私聊群参数不能为空");
            return null;
        }
        CommonResponse<DoctorDaGroupVO> response = null;
        try {
            response = imGroupCommonApi.joinAndGetDoctorDaGroup(dto);
            if (response == null || !response.isSuccess()) {
                log.error("调用IM获取医生私聊群异常param：{} ,response:{}", JSONUtil.toJsonStr(dto), JSONUtil.toJsonStr(response));
            }
            return response.getData();
        } catch (Exception e) {
            log.error("调用IM获取医生私聊群异常param：{}", JSONUtil.toJsonStr(dto), e);
        }
        return null;
    }


    /**
     * 加入群聊
     *
     * @param dto
     * @return
     */
    public void addGroupMember(GroupMemberDTO dto) {
        if (ObjectUtil.isNull(dto)) {
            log.error("查询医生私聊群Id参数不能为空");
        }
        try {
            CommonResponse<Void> response = imServiceApi.addGroupMember(dto);
            if (response.isSuccess() && response.getData() != null) {
                log.error("加入群成员异常,response:{},param:{}", response, JSONUtil.toJsonStr(dto));
            }
        } catch (Exception e) {
            log.error("invoke addGroupMember an error occurred!", e);
        }
    }

    public GroupVO commonCreateGroup(CommonCreateGroupDTO dto) {
        log.info("调用IM创建群param:{}", JSONUtil.toJsonStr(dto));
        GroupVO groupVO = null;
        if (Objects.isNull(dto)) {
            log.error("调用IM创建群参数不能为空");
            return groupVO;
        }
        try {
            groupVO = imGroupCommonApi.commonCreateGroup(dto);
            if (groupVO == null) {
                log.error("调用IM创建群异常param:{}", JSONUtil.toJsonStr(dto));
            }
        } catch (Exception e) {
            log.error("调用IM创建群异常param:{}", JSONUtil.toJsonStr(dto), e);
        }
        return groupVO;
    }

    public List<ImMsgRecordVO> getChatRecordsByMsgIds(List<Long> imMsgIds) {
        try {
            CommonResponse<List<ImMsgRecordVO>> result = imChatRecordApi.getChatRecordsByMsgIds(imMsgIds);
            if (result.isSuccess()) {
                return result.getData();
            }
            log.info("imChatRecordApi.commonCreateGroup, msgIds:{}, result:{}", JSONObject.toJSONString(imMsgIds), result);
        } catch (Exception e) {
            log.info("imChatRecordApi.commonCreateGroup, msgIds:{},e", JSONObject.toJSONString(imMsgIds), e);
        }
        throw new BusinessException(ExceptionCodes.FAILED);
    }

    public String getGroupIdByOwnerAndPatientId(Long ucDoctorId, Long ucPatientId) {
        log.info("查询三方群聊,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        try {
            CommonResponse<String> commonResponse = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            if (Objects.nonNull(commonResponse) && commonResponse.isSuccess()) {
                return commonResponse.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("imServiceApi,getGroupIdByOwnerAndPatientId:e", e);
            throw new com.drstrong.health.common.exception.BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public MsgVO sendCustomMessageWithGroup(CustomMessageDTO customMessageDTO) {
        log.info("imServiceApi.sendCustomMessageWithGroup,req:{}", JSONObject.toJSONString(customMessageDTO));
        try {
            CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
            if (Objects.nonNull(response) && response.isSuccess()) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("imServiceApi,getGroupIdByOwnerAndPatientId:e", e);
        }
        throw new com.drstrong.health.common.exception.BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * 获取群聊id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public PatientGroupChatIdDTO getPatientGroupChatIdByGroupType(Long ucPatientId, Long ucDoctorId, Integer groupType) {
        try {
            CommonResponse<PatientGroupChatIdDTO> privateGroup = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            log.info("调用IM获取群id，Param:ucDoctorId：{}， ucPatientId:{}, groupType:{},privateGroup:{}", ucDoctorId, ucPatientId, groupType, JSON.toJSONString(privateGroup));
            if (null != privateGroup && privateGroup.isSuccess()) {
                return privateGroup.getData();
            }
        } catch (Exception e) {
            log.error("调用IM获取群id异常，ucDoctorId：{}， ucPatientId:{}, groupType:{}", ucDoctorId, ucPatientId, groupType, e);
            throw new com.drstrong.health.common.exception.BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new com.drstrong.health.common.exception.BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * 获取群聊id
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public String getGroup(Long ucPatientId, Long ucDoctorId, Integer groupType){
        try {
            CommonResponse<PatientGroupChatIdDTO> privateGroup = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
            log.info("调用IM获取群id，Param:ucDoctorId：{}， ucPatientId:{}, groupType:{},privateGroup:{}", ucDoctorId, ucPatientId, groupType, JSON.toJSONString(privateGroup));
            if (null != privateGroup && privateGroup.isSuccess()) {
                PatientGroupChatIdDTO patientGroupChatIdByGroupType = privateGroup.getData();
                ImGroupTypeEnum imGroupTypeEnum = ImGroupTypeEnum.getByValue(groupType);
                switch (imGroupTypeEnum) {
                    case DOCTOR_PATIENT_GROUP:
                        return patientGroupChatIdByGroupType.getGroupId();
                    case PATIENT_PRIVATE_GROUP:
                        return patientGroupChatIdByGroupType.getPrivateGroupId();
                    case PATIENT_MEDICAL_GUIDE_GROUP:
                        return patientGroupChatIdByGroupType.getGuideConsultGroupId();
                    case DOCTOR_PRIVATE_GROUP:
                        return patientGroupChatIdByGroupType.getDoctorGroupId();
                    default:
                        break;
                }
                throw new com.drstrong.health.common.exception.BusinessException("获取群聊失败");
                
            }
        } catch (Exception e) {
            log.error("调用IM获取群id异常，ucDoctorId：{}， ucPatientId:{}, groupType:{}", ucDoctorId, ucPatientId, groupType, e);
            throw new com.drstrong.health.common.exception.BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new com.drstrong.health.common.exception.BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
    }
    

}
