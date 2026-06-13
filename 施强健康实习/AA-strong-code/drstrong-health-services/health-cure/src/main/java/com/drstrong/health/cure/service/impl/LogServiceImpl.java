package com.drstrong.health.cure.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.CreatorTypeEnum;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.ILogService;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.vo.consult.CureConsultListVO;
import com.drstrong.health.cure.vo.reserve.CureReserveOrderVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 服务日志
 */
@Service
@Slf4j
public class LogServiceImpl implements ILogService {

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ICureConsultService cureConsultService;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Override
    public void pushOnlineInquiryLog(CureConsult cureConsult) {
        log.info("在线问诊日志:参数{}", cureConsult);
        Long ucDoctorId = Optional.ofNullable(cureConsult.getDoctorId()).orElse(-1L);

        CureConsultListVO cureConsultListVO = cureConsultService.getCureConsultListVoById(cureConsult.getId());
        log.info("问诊服务记录快照:{}", cureConsultListVO);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(ucDoctorId)
                .logType(HealthArchivesOperateTypeEnum.ONLINE_INQUIRY.getLogType())
                .operationType(HealthArchivesActionTypeEnum.BEGIN.getActionType())
                .snapshot(JSON.toJSONString(cureConsultListVO))
                .build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(cureConsult.getId().toString())
                .objectId(cureConsult.getPatientId().toString())
                .createdAt(new Date())
                .createdById(this.getCreatedIdByCureConsult(cureConsult))
                .uploaderType(this.getUploaderTypeByCureConsult(cureConsult))
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送在线问诊操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushAppointmentRegisterLog(CureReserveOrder cureReserveOrder, Integer operationType, Long uploadUcId, Integer uploadType) {
        log.info("预约挂号日志:参数{}", cureReserveOrder);

        CureReserveOrderVO cureReserveOrderVO = this.buildCureReserveOrderVoByCureReserveOrder(cureReserveOrder);
        log.info("预约挂号日志记录快照:{}", cureReserveOrderVO);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(cureReserveOrder.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.APPOINTMENT_REGISTER.getLogType())
                .operationType(operationType)
                .snapshot(JSON.toJSONString(cureReserveOrderVO))
                .build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(cureReserveOrder.getId().toString())
                .objectId(cureReserveOrder.getUcPatientId().toString())
                .createdAt(new Date())
                .createdById(uploadUcId.toString())
                .uploaderType(uploadType)
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送预约挂号操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    private CureReserveOrderVO buildCureReserveOrderVoByCureReserveOrder(CureReserveOrder cureReserveOrder) {
        CureReserveOrderVO cureReserveOrderVO = new CureReserveOrderVO();
        if (Objects.nonNull(cureReserveOrder)) {
            PatientVO patientVO = patientFacade.selectById(cureReserveOrder.getPatientId()).getData();

            BeanUtils.copyProperties(cureReserveOrder, cureReserveOrderVO);
            cureReserveOrderVO.setReserveDate(DateStrUtil.dateDealAndYear(cureReserveOrder.getReserveDate()));
            cureReserveOrderVO.setPatientHeadUrl(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(""));
        }
        return cureReserveOrderVO;
    }

    /**
     * 通过CureConsult转化获取上传人类型
     */
    private String getCreatedIdByCureConsult(CureConsult cureConsult) {
        CreatorTypeEnum creatorTypeEnum = CreatorTypeEnum.getByValue(cureConsult.getCreatorType());
        switch (creatorTypeEnum) {
            case PATIENT:
                return cureConsult.getPatientId().toString();
            case DOCTOR:
                return cureConsult.getDoctorId().toString();
            case ASSISTANT:
                return cureConsult.getDoctorAssistantId().toString();
            default:
        }
        return null;
    }

    /**
     * 通过CureConsult转化获取上传人类型
     */
    private Integer getUploaderTypeByCureConsult(CureConsult cureConsult) {
        CreatorTypeEnum creatorTypeEnum = CreatorTypeEnum.getByValue(cureConsult.getCreatorType());
        switch (creatorTypeEnum) {
            case PATIENT:
                return AccountTypeEnum.PATIENT.getValue();
            case DOCTOR:
                return AccountTypeEnum.DOCTOR.getValue();
            case ASSISTANT:
                return AccountTypeEnum.ASSISTANT.getValue();
            default:
        }
        return null;
    }

    @Override
    public void sendSaveOrUpdateConsultFeeConfigLog(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto, Long consultFeeConfigId) {
        try {
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("consultFeeConfigSaveRequest", JSONUtil.toJsonStr(consultFeeConfigSaveDto));
            paramMap.put("businessType", "saveOrUpdate");

            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.SET_CONSULT_FEE_CONFIG)
                    .tag(logTag)
                    .businessId(consultFeeConfigId.toString())
                    .objectId(consultFeeConfigId.toString())
                    .createdAt(new Date())
                    .createdById(consultFeeConfigSaveDto.getOperatorId().toString())
                    .uploaderType(consultFeeConfigSaveDto.getOperatorRole())
                    .contentMaps(paramMap)
                    .build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
            log.info("保存{}费操作日志成功，参数为:{}", ConsultFeeConfigServiceTypeEnum.getServiceTypeName(consultFeeConfigSaveDto.getServiceType()), msg);
        } catch (Exception e) {
            log.error("保存{}费操作日志失败,参数为:{},异常信息为:{}", ConsultFeeConfigServiceTypeEnum.getServiceTypeName(consultFeeConfigSaveDto.getServiceType())
                    , JSONUtil.toJsonStr(consultFeeConfigSaveDto), e);
        }
    }

    @Override
    public void sendUpdateGlobalConsultFeeStatusLog(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        try {
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("consultFeeConfigSaveRequest", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest));
            paramMap.put("businessType", "updateGlobalConsultFeeStatus");

            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.SET_CONSULT_FEE_CONFIG)
                    .tag(logTag)
                    .businessId(updateGlobalConsultFeeRequest.getConsultFeeConfigId().toString())
                    .objectId(updateGlobalConsultFeeRequest.getConsultFeeConfigId().toString())
                    .createdAt(new Date())
                    .createdById(updateGlobalConsultFeeRequest.getOperatorId().toString())
                    .uploaderType(updateGlobalConsultFeeRequest.getOperatorRole())
                    .contentMaps(paramMap)
                    .build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
            log.info("更新医生全局图文咨询费的启用状态，操作日志发送成功，参数为:{}", msg);
        } catch (Exception e) {
            log.error("更新医生全局图文咨询费的启用状态操作日志失败,参数为:{},异常信息为:{}", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest), e);
        }
    }

    @Override
    public void sendDeleteGlobalConsultFeeLog(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        try {
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("consultFeeConfigSaveRequest", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest));
            paramMap.put("businessType", "deleteGlobalConsultFee");

            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.SET_CONSULT_FEE_CONFIG)
                    .tag(logTag)
                    .businessId(updateGlobalConsultFeeRequest.getConsultFeeConfigId().toString())
                    .objectId(updateGlobalConsultFeeRequest.getConsultFeeConfigId().toString())
                    .createdAt(new Date())
                    .createdById(updateGlobalConsultFeeRequest.getOperatorId().toString())
                    .uploaderType(updateGlobalConsultFeeRequest.getOperatorRole())
                    .contentMaps(paramMap)
                    .build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
            log.info("删除医生全局图文咨询费，操作日志发送成功，参数为:{}", msg);
        } catch (Exception e) {
            log.error("删除医生全局图文咨询费操作日志失败,参数为:{},异常信息为:{}", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest), e);
        }
    }

    @Override
    public void sendDeletePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        try {
            for (Long configId : saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList()) {
                Map<String, String> paramMap = Maps.newHashMap();
                paramMap.put("consultFeeConfigSaveRequest", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest));
                paramMap.put("businessType", "deletePatientConsultFee");

                HealthLog build = HealthLog.builder()
                        .source(HealthLogConstant.SET_CONSULT_FEE_CONFIG)
                        .tag(logTag)
                        .businessId(configId.toString())
                        .objectId(configId.toString())
                        .createdAt(new Date())
                        .createdById(saveOrUpdatePatientConsultFeeRequest.getOperatorId().toString())
                        .uploaderType(saveOrUpdatePatientConsultFeeRequest.getOperatorRole())
                        .contentMaps(paramMap)
                        .build();
                BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
                mqMessageHandler.sendMsg(logTopic, logTag, msg);
                log.info("删除医生指定患者图文咨询费，操作日志发送成功，参数为:{}", msg);
            }
        } catch (Exception e) {
            log.error("删除医生指定患者图文咨询费操作日志失败,参数为:{},异常信息为:{}", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest), e);
        }
    }

    @Override
    public void sendSaveOrUpdatePatientConsultFeeConfigLog(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest, List<Long> logConfigIds) {
        try {
            for (Long configId : logConfigIds) {
                Map<String, String> paramMap = Maps.newHashMap();
                paramMap.put("consultFeeConfigSaveRequest", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest));
                paramMap.put("businessType", "saveOrUpdatePatientConsultFeeConfigLog");

                HealthLog build = HealthLog.builder()
                        .source(HealthLogConstant.SET_CONSULT_FEE_CONFIG)
                        .tag(logTag)
                        .businessId(configId.toString())
                        .objectId(configId.toString())
                        .createdAt(new Date())
                        .createdById(saveOrUpdatePatientConsultFeeRequest.getOperatorId().toString())
                        .uploaderType(saveOrUpdatePatientConsultFeeRequest.getOperatorRole())
                        .contentMaps(paramMap)
                        .build();
                BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
                mqMessageHandler.sendMsg(logTopic, logTag, msg);
                log.info("新增或者更新医生指定患者图文咨询费，操作日志发送成功，参数为:{}", msg);
            }
        } catch (Exception e) {
            log.error("新增或者更新医生指定患者图文咨询费操作日志失败,参数为:{},异常信息为:{}", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest), e);
        }
    }
}
