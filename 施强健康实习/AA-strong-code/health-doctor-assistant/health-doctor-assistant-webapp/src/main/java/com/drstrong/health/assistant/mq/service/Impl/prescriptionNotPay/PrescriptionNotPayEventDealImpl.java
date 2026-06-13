package com.drstrong.health.assistant.mq.service.Impl.prescriptionNotPay;

import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PrescriptionNotPayEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constant.MsgContentConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.handler.ImMessageHandler;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CreatePrivateGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.CreatPrivateGroupVO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author liping
 * @since 2022/11/24
 * 待购工单-处方待支付事件
 */
@Slf4j
@Component("prescriptionNotPayEventDeal")
public class PrescriptionNotPayEventDealImpl implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ImMessageHandler imMessageHandler;

    @Value("${send.msg.switch:true}")
    private boolean sendMsgSwitch;

    @Value("${prescription.expire.hour:72}")
    private Integer prescriptionExpirHour;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RecomStatusJudgeMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RecomStatusJudgeMqMsg.class);
        PrescriptionNotPayEventReq req = new PrescriptionNotPayEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        BsUserInfoVO bdVo = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        if (bdVo == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        req.setBelongUserId(bdVo.getUcUserId());
        req.setBelongUserErpSn(bdVo.getErpId());
        req.setPriority(WorkOrderPriority.HIGH.getCode());
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setExtraInfo(buildExtraInfo(msg, bdVo));
        return (JSONObject) JSONObject.toJSON(req);
    }


    private HealthExtraInfo buildExtraInfo(RecomStatusJudgeMqMsg message, BsUserInfoVO bdVo) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setPrescriptionId(message.getRecomId());

        PatientVO patientVo = workOrderEventParent.getPatientInfoById(message.getPatientId());
        healthExtraInfo.setPatientId(message.getPatientId());
        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setUcPatientName(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());

        DoctorVO doctorVo = workOrderEventParent.getDoctorInfoById(message.getDoctorId());
        healthExtraInfo.setDoctorId(message.getDoctorId());
        healthExtraInfo.setUcDoctorId(doctorVo.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVo.getName());

        healthExtraInfo.setUcBDId(bdVo.getUcUserId());
        healthExtraInfo.setUcBDName(bdVo.getUserName());
        healthExtraInfo.setIcon(patientVo.getHeadUrl());

        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(patientVo.getUcUserId(), doctorVo.getUcUserId());
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        if(!StringUtils.isEmpty(dto.getPrivateGroupId())){
            healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());
        } else {
            //创建医患私聊群
            healthExtraInfo.setAssistantPatientGroupId(createPrivateGroup(message.getDoctorId(), message.getPatientId(), bdVo));
        }
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        healthExtraInfo.setSerialNumber(message.getRecomSerialNumber());
        String workOrderTask = String.format(DoctorAssistantConstant.TO_BE_PAY, doctorVo.getName(), patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName(), prescriptionExpirHour);
        healthExtraInfo.setWorkOrderTask(workOrderTask);
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName());

        sendMsg(patientVo.getUcUserId(), doctorVo.getUcUserId(), patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName(), doctorVo.getName());
        return healthExtraInfo;
    }


    private void sendMsg(Long ucPatientId, Long ucDoctorId, String patientName, String doctorName) {
        if (sendMsgSwitch) {
            log.info("发送处方待购话术, ucPatientId:{} ,ucDoctorId:{}", ucPatientId, ucDoctorId);
            CommonResponse<PatientGroupChatIdDTO> groupChatIdResponse = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
            if (groupChatIdResponse != null && groupChatIdResponse.isSuccess() && Objects.nonNull(groupChatIdResponse.getData())) {
                try {
                    if (StringUtils.isBlank(groupChatIdResponse.getData().getGroupId())) {
                        log.error("发送处方待购话术，sendDoctorSystemMsgToGroup时groupId为空");
                        return;
                    }

                    System50Msg system50Msg = new System50Msg();
                    system50Msg.setToPatient(String.format(MsgContentConstant.PRESCRIPTION_NOT_PAY_TO_PATIENT, patientName));
                    system50Msg.setToBd(String.format(MsgContentConstant.PRESCRIPTION_NOT_PAY_TO_BD, doctorName, patientName));
                    imMessageHandler.sendCustomMessageToGroupByAdmin(groupChatIdResponse.getData().getGroupId(), MsgTypeEnum.PRESCRIPTION_NOT_PAY_REMIND.getBusinessType(), system50Msg);

                } catch (Exception e) {
                    log.error("发送处方待购话术，sendDoctorSystemMsgToGroup时异常", e);
                }
            } else {
                log.error("发送处方待购话术获取群聊信息异常,ucPatientId:{} ,ucDoctorId:{}, groupChatIdResponse:{}", ucPatientId, ucDoctorId, JSONUtil.toJsonStr(groupChatIdResponse));
            }
        }
    }

    private String createPrivateGroup(Long doctorId, Long patientId, BsUserInfoVO bsUserInfoVO){
        // 如果群聊不存在 创建群聊
        CreatePrivateGroupDTO createGroupDTO = new CreatePrivateGroupDTO();
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoById(doctorId);
        PatientVO patientVO = workOrderEventParent.getPatientInfoById(patientId);

        // 群信息设置
        createGroupDTO.setDoctorName(doctorVO.getName());
        createGroupDTO.setDoctorId(doctorVO.getUcUserId());
        // 患者信息
        String patientName = "";
        if(patientVO.getName() != null){
            patientName = patientVO.getName();
        }else {
            if (patientVO.getNickName()!=null){
                patientName = patientVO.getNickName();
            }else {
                patientName = "患者" + patientVO.getUcUserId();
            }
        }
        // 患者信息
        GroupMemberDTO patientGroupMemberDTO = new GroupMemberDTO();
        patientGroupMemberDTO.setUserId(patientVO.getUcUserId());
        patientGroupMemberDTO.setHeadUrl(patientVO.getHeadUrl() != null ? patientVO.getHeadUrl() : "");
        patientGroupMemberDTO.setIdentityType(GroupMemberContant.PATIENT);
        patientGroupMemberDTO.setUsername(patientName);

        GroupMemberDTO bd = new GroupMemberDTO();
        bd.setIdentityType(GroupMemberContant.ASSISTANT);
        bd.setUserId(bsUserInfoVO.getUcUserId());
        bd.setUsername(bsUserInfoVO.getUserName());

        // 群信息设置
        createGroupDTO.setOwner(patientVO.getUcUserId());
        createGroupDTO.setOwnerInfo(patientGroupMemberDTO);
        createGroupDTO.setGroupMembers(Arrays.asList(bd));
        createGroupDTO.setGroupName(patientName + "-" + createGroupDTO.getDoctorName());

        CommonResponse<CreatPrivateGroupVO> creatPrivateGroupVO = imServiceApi.createPrivateGroup(createGroupDTO);
        if (!creatPrivateGroupVO.isSuccess()){
            log.error("prescriptionNotPayEventDeal-creat-Private-Group error CommonResponse:{},doctorId:{},patientId:{}",  creatPrivateGroupVO, doctorId, patientId);
            throw new BusinessException("创建私聊群失败");
        }
        log.info("prescriptionNotPayEventDeal-creat-Private-Group success CommonResponse:{},doctorId:{},patientId:{}", creatPrivateGroupVO, doctorVO.getUcUserId(), patientVO.getUcUserId());
        return creatPrivateGroupVO.getData().getGroupId();
    }
}
