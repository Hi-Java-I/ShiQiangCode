package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskRecordResponse;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.IDaSatisfactionEvaluationService;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.assistant.service.IExitGroupService;
import com.drstrong.health.assistant.service.ISubTaskService;
import com.drstrong.health.assistant.util.JacksonUtils;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.SatisfactionEvaluationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.DaGroupsChangeDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class IExitGroupServiceImpl implements IExitGroupService {

    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private IEffectiveWorkService iEffectiveWorkService;

    @Autowired
    private ImChatRecordApi chatRecordApi;

    @Autowired
    private IDaSatisfactionEvaluationService evaluationService;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private ImRemotePlus impRemotePlus;

    @Resource
    private DaDoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private ISubTaskService subTaskService;

    @Value(value = "${join.and.exit.group.switch:true}")
    private boolean joinAndExitGroupSwitch;
    @Autowired
    private MedicalGuideRecordServiceImpl medicalGuideRecordServiceImpl;

    @Override
    public void finishWorkOrderExitGroup(Long ucDoctorId, Long ucPatientId, Long daUcUserId) {
        if (Objects.isNull(daUcUserId) || Objects.isNull(ucPatientId)) {
            return;
        }
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setUcDoctorId(ucDoctorId);
        req.setUcPatientId(ucPatientId);
        req.setStateList(Lists.newArrayList(WorkOrderState.DOING.getCode()));
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        DaDoctorAssistantVO doctorAssistantInfo = workOrderEventParent.getDoctorAssistantInfo(daUcUserId);
//        req.setBelongUserErpSn(doctorAssistantInfo.getErpId());
        //查询当前医患下处理中工单
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> workOrderListResult = workOrderCenterFeignClient.queryWorkOrder(req);
        //获取群聊id
        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfo(ucPatientId, ucDoctorId);
        if (CollectionUtils.isEmpty(workOrderListResult.getData())) {
            log.info("不存在处理中的工单");
            assistantExitGroup(dto, daUcUserId);
            //sendSatisfactionEvaluationMsg(dto, daUcUserId, ucPatientId);
        } else {
            log.info("存在处理中的工单,workOrderIds:{}", workOrderListResult.getData().stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList()));
            //当前医患存在处理中工单，校验是否包含当前医助的，不包含则退群
            boolean exitGroup = Boolean.TRUE;
            for (WorkOrderInfoRespDto work : workOrderListResult.getData()) {
                HealthExtraInfo extraInfo = JSON.parseObject(work.getExtraInfo(), HealthExtraInfo.class);
                if (Objects.equals(doctorAssistantInfo.getErpId(), extraInfo.getErpSn())) {
                    exitGroup = Boolean.FALSE;
                }
            }
            if (exitGroup) {
                log.info("处理中工单不包含当前医助退群");
                assistantExitGroup(dto, daUcUserId);
            }
        }
    }


    @Override
    @Async("asyncServiceExecutor")
    public void initSatisfactionEvaluation(String groupId, Long ucPatientId) {
        if (StringUtils.isEmpty(groupId)) {
            return;
        }
        String currentFormatDateTime = DateUtil.getCurrentFormatDateTime();
        String redisKey = RedisKeyGenerator.genSatisfactionEvaluationGroupKey(groupId);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            log.info("当前患者存在处理中工单,groupId:{},ucPatientId:{},ucDoctorId:{}", groupId, ucPatientId);
            return;
        }
        log.info("当前患者不存在处理中工单，服务开始，ucPatientId:{},groupId:{}",ucPatientId, groupId);
        redisTemplate.opsForValue().set(redisKey, currentFormatDateTime);
    }


    @Override
    @Async("asyncServiceExecutor")
    public void finishWorkOrderExitGroupV2(Long workOrderId, Long ucDoctorId, Long ucPatientId, String erpId) {
        log.info("健管完成工单处理退群,workOrderId:{},ucDoctorId:{}, ucPatientId:{}, erpId:{}", workOrderId, ucDoctorId, ucPatientId, erpId);
        if (ObjectUtil.isNull(workOrderId) || StrUtil.isEmpty(erpId)) {
            log.warn("工单id为空,ucDoctorId:{},ucPatientId:{},erpId:{}", ucDoctorId, ucPatientId, erpId);
            return;
        }

        DaDoctorAssistantVO daDoctorAssistantVO = doctorAssistantFeignPlus.selectByErpId(erpId);
        if (ObjectUtil.isNull(daDoctorAssistantVO) || Objects.isNull(daDoctorAssistantVO.getUcUserId())) {
            log.warn("健管不存在,erpId:{}", erpId);
            return;
        }

        //当前完成的工单
        WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        //导诊工单特殊处理
        if (ObjectUtil.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrderInfo.getBusinessType())) {
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordServiceImpl.getByWorkOrderId(workOrderId);
            ucDoctorId = Optional.ofNullable(medicalGuideRecordEntity).map(MedicalGuideRecordEntity::getUcDoctorId).orElse(null);
        }

        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(erpId);
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setBelongUserId(letaoUserId);

        //所有处理中的工单
        List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);

        if (ObjectUtil.isNotNull(workOrderInfo)) {
            if (ObjectUtil.isNotNull(ucPatientId) && (ObjectUtil.equals(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                    || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfo.getBusinessType()))) {
                //导诊群处理
                PatientGroupChatIdDTO patientGroup = impRemotePlus.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                if (ObjectUtil.isNull(patientGroup) || StrUtil.isEmpty(patientGroup.getGuideConsultGroupId())) {
                    log.warn("导诊群不存在，workOrderId:{},ucPatientId:{}", workOrderInfo.getId(), ucPatientId);
                    return;
                }
                impRemotePlus.removeGroupMember(patientGroup.getGuideConsultGroupId(), daDoctorAssistantVO.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
            }
        }

        if (ObjectUtil.equals(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
            if (joinAndExitGroupSwitch) {
                DaGroupsChangeDTO dto = new DaGroupsChangeDTO()
                        .setUcUserId(daDoctorAssistantVO.getUcUserId())
                        .setGroupTypeList(Arrays.asList(
                                ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                                ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(),
                                ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()));

                ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse = subTaskService.reserveSubTaskQueryList(workOrderId, SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode());
                dto.setUcPatientId(reserveSubTaskQueryListResponse.getReserveSubTaskRecordResponse().stream().map(ReserveSubTaskRecordResponse::getUcPatientId).collect(Collectors.toList()));
                dto.setUcDoctorId(reserveSubTaskQueryListResponse.getUcDoctorId());

                log.info("复诊提醒退出群聊组 workOrderId:{},  DaGroupsChangeDTO:{}", workOrderId, dto);
                imServiceApi.removeGroups(dto);
            }
        }


        // 医患群、患者私聊群
        if (ObjectUtil.isNotNull(ucDoctorId) && ObjectUtil.isNotNull(ucPatientId)) {
            boolean existDoctorPatientGroup = Boolean.TRUE;
            for (WorkOrderInfoResp workOrder : respList) {
                HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                if (Objects.equals(info.getUcDoctorId(), ucDoctorId) && Objects.equals(info.getUcPatientId(), ucPatientId) && !Objects.equals(workOrder.getId(), workOrderId)) {
                    existDoctorPatientGroup = Boolean.FALSE;
                    break;
                }
            }
            if (BooleanUtil.isTrue(existDoctorPatientGroup)) {
                log.info("完成工单退出医患/换着私聊群：workOrderId:{},ucDoctorId:{}, ucPatientId:{}", workOrderInfo.getId(), ucDoctorId, ucPatientId);
                PatientGroupChatIdDTO chatId = impRemotePlus.getPatientGroupChatId(ucPatientId, ucDoctorId);
                assistantExitGroup(chatId, daDoctorAssistantVO.getUcUserId());
            }
        }

        //退医生私聊群，不存在该医生任何处理中工单
        if(ObjectUtil.isNotNull(ucDoctorId)){
            boolean exitDoctorDaGroup = Boolean.TRUE;
            if (CollUtil.isEmpty(respList)) {
                exitDoctorDaGroup = Boolean.TRUE;
            } else {
                for (WorkOrderInfoResp workOrder : respList) {
                    HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                    if (ObjectUtil.notEqual(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())
                            && Objects.equals(info.getUcDoctorId(), ucDoctorId) && !Objects.equals(workOrder.getId(), workOrderId)) {
                        exitDoctorDaGroup = Boolean.FALSE;
                        break;
                    }
                }
            }
            if (BooleanUtil.isTrue(exitDoctorDaGroup)) {
                String doctorDaGroupId = impRemotePlus.getDoctorDaGroupId(ucDoctorId);
                if (StrUtil.isEmpty(doctorDaGroupId)) {
                    log.info("私聊群不存在,ucDoctorId:{}", ucDoctorId);
                    return;
                }
                log.info("不存在该医生处理中的工单，退出私聊群,doctorDaGroupId:{}, ucDoctorId:{}", doctorDaGroupId, ucDoctorId);
                impRemotePlus.removeGroupMember(doctorDaGroupId, daDoctorAssistantVO.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
            }
        }
    }

    //最后一个退群&完成最后一个工单&健管患者各发送一条以上话术&包含一条以上有效工单(系统推送满意度评价消息)
    private void sendSatisfactionEvaluationMsg(PatientGroupChatIdDTO chatId, Long daUcUserId, Long ucPatientId) {
        boolean whetherPush = Boolean.FALSE;
        String groupId = chatId.getGroupId();
        String redisKey = RedisKeyGenerator.genSatisfactionEvaluationGroupKey(groupId);
        String redisValue = redisTemplate.opsForValue().get(redisKey);
        log.info("发送满意度评价,redisKey:{}", redisKey);
        if (StringUtils.isEmpty(redisValue)) {
            return;
        }
        log.info("发送满意度评价,开始日期:{}", redisValue);
        Date startTime = DateUtil.parseStrToDateTime(redisValue);
        Date endTime = DateUtil.getCurrentDate();
        List<EffectiveWork> workList = iEffectiveWorkService.getByGroupIdAndTime(groupId, startTime, endTime);
        log.info("发送满意度评价,有效工单:{}", workList);
        // 没有有效工单或者健管没有在(三方群/私聊群说过话)，不发送满意度评价
        List<String> groupList = Stream.of(chatId.getPrivateGroupId(), chatId.getGroupId()).filter(Objects::nonNull).collect(Collectors.toList());
        CommonResponse<Boolean> daResponse = chatRecordApi.whetherUsersChatInGroups(groupList, null, AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), startTime.getTime(), endTime.getTime(),null);
        //健管患者在三方或私聊聊过天才推送满意度评价
        if(daResponse.isSuccess() && daResponse.getData()){
            CommonResponse<Boolean> pResponse = chatRecordApi.whetherUsersChatInGroups(groupList, ucPatientId, AccountTypeEnum.PATIENT.getValue(), startTime.getTime(), endTime.getTime(),null);
            if(pResponse.isSuccess() && pResponse.getData()){
                whetherPush = Boolean.TRUE;
            }
        }
        if (CollectionUtils.isNotEmpty(workList) && whetherPush) {
            //更新有效工单表满意度字段
            List<Long> effectiveWorkIds = workList.stream().map(EffectiveWork::getId).collect(Collectors.toList());
            log.info("更新有效工单表满意度字段,有效id:{}", effectiveWorkIds);
            DaSatisfactionEvaluation evaluation = evaluationService.createEvaluation(ucPatientId, startTime, endTime, effectiveWorkIds);
            if (Objects.nonNull(evaluation.getId())) {
                SatisfactionEvaluationMessage message = new SatisfactionEvaluationMessage();
                message.setUcPatientId(ucPatientId);
                message.setPrivateGroupId(chatId.getPrivateGroupId());
                message.setId(evaluation.getId());
                message.setEvaluateResult(YesNoEnum.NO.getValue());
                log.info("当前患者不存在处理中工单，服务结束发送满意度评价消息，ucPatientId:{},groupId:{},effectiveWorkIds:{}",ucPatientId, groupId, effectiveWorkIds);
                imServiceApi.sendCustomMessageToGroupByAdmin(chatId.getPrivateGroupId(), String.valueOf(MsgTypeEnum.SATISFACTION_WAIT_EVALUATION.getBusinessType()), JacksonUtils.beanToMap(message));
            }
        } else {
            log.info("不符合满意度评价,有效工单数量,num:{},是否存在聊天,boolean:{}", workList.size(), whetherPush);
        }
        redisTemplate.delete(redisKey);
    }

    private void assistantExitGroup(PatientGroupChatIdDTO dto, Long daUcUserId) {
        if (StringUtils.isNotEmpty(dto.getGroupId())) {
            log.info("完成工单退出三方群,,daUcUserId:{}, groupId:{}", daUcUserId, dto.getGroupId());
            imServiceApi.removeGroupMember(dto.getGroupId(), daUcUserId, UserTypeEnum.DOCTOR_ASSISTANT);
        }
        if (StringUtils.isNotEmpty(dto.getPrivateGroupId())) {
            log.info("完成工单退出私聊群,daUcUserId:{},privateGroupId:{}", daUcUserId, dto.getPrivateGroupId());
            imServiceApi.removeGroupMember(dto.getPrivateGroupId(), daUcUserId, UserTypeEnum.DOCTOR_ASSISTANT);
        }
    }
}
